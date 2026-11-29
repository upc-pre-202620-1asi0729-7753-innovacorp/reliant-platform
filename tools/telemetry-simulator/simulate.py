#!/usr/bin/env python3
"""
Reliant telemetry simulator: stands in for the PLC gateway (US52).

Signs in to the platform, reads the ACTIVE recipe of an HVOF system and pushes reading batches to
POST /api/v1/hvof-systems/{id}/readings at a fixed interval, exactly as the Raspberry Pi gateway does
with the tags read from the CompactLogix over EtherNet/IP. Values wander around each setpoint; every
--deviate-every batches one parameter is pushed into the warning or shutdown band so fault cases and
alerts can be demonstrated. The spray_active flag toggles every --pass-every batches to delimit passes,
and recipe_number carries the recipe loaded in the controller (use --controller-recipe to simulate a
mismatch).

Requires only the standard library (Python 3.10+).

Example:
  python simulate.py --api http://localhost:8080 --email operator@fesa.com.pe --password secret \
      --hvof-system 1 --interval 2 --batch 5 --deviate-every 6
"""
import argparse
import json
import random
import sys
import time
import urllib.error
import urllib.request


def call(method, url, token=None, body=None):
    data = None if body is None else json.dumps(body).encode("utf-8")
    request = urllib.request.Request(url, data=data, method=method)
    request.add_header("Content-Type", "application/json")
    request.add_header("Accept", "application/json")
    if token:
        request.add_header("Authorization", f"Bearer {token}")
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            payload = response.read().decode("utf-8")
            return response.status, (json.loads(payload) if payload else None)
    except urllib.error.HTTPError as error:
        payload = error.read().decode("utf-8")
        return error.code, (json.loads(payload) if payload else None)


def main():
    parser = argparse.ArgumentParser(description="Reliant telemetry simulator (PLC gateway stand-in)")
    parser.add_argument("--api", default="http://localhost:8080", help="Platform base URL")
    parser.add_argument("--email", required=True)
    parser.add_argument("--password", required=True)
    parser.add_argument("--hvof-system", type=int, required=True, help="HVOF system id")
    parser.add_argument("--recipe", type=int, help="Recipe number to read the bands from (default: first ACTIVE recipe)")
    parser.add_argument("--controller-recipe", type=int, help="Recipe number reported by the controller (default: same as --recipe)")
    parser.add_argument("--interval", type=float, default=2.0, help="Seconds between batches")
    parser.add_argument("--batch", type=int, default=5, help="Readings per parameter per batch")
    parser.add_argument("--batches", type=int, default=0, help="Stop after this many batches (0 = run until Ctrl+C)")
    parser.add_argument("--deviate-every", type=int, default=6, help="Push one parameter out of band every N batches (0 = never)")
    parser.add_argument("--pass-every", type=int, default=4, help="Toggle spray_active every N batches (0 = never)")
    args = parser.parse_args()

    status, token_response = call("POST", f"{args.api}/api/v1/tokens", body={"email": args.email, "password": args.password})
    if status != 200:
        sys.exit(f"Sign-in failed ({status}): {token_response}")
    token = token_response["token"]

    status, recipes = call("GET", f"{args.api}/api/v1/recipes?hvofSystemId={args.hvof_system}", token)
    if status != 200:
        sys.exit(f"Cannot read recipes of HVOF system {args.hvof_system} ({status}): {recipes}")
    active = [r for r in recipes if r["status"] == "ACTIVE" and (args.recipe is None or r["recipeNumber"] == args.recipe)]
    if not active:
        sys.exit("No ACTIVE recipe found for the HVOF system; publish one first")
    recipe = active[0]
    controller_recipe = args.controller_recipe if args.controller_recipe is not None else recipe["recipeNumber"]
    parameters = recipe["parameters"]
    print(f"Simulating {len(parameters)} parameters of recipe {recipe['recipeNumber']} ({recipe['name']}); controller reports recipe {controller_recipe}")

    batch_number = 0
    spray_active = False
    while args.batches == 0 or batch_number < args.batches:
        batch_number += 1
        now = int(time.time() * 1000)
        readings = [{"epochMillis": now, "plcClockOffsetMillis": 0, "tagPath": "HVOF.Recipe_Number", "parameter": "recipe_number",
                     "subsystemId": None, "partId": None, "value": controller_recipe}]
        if args.pass_every and batch_number % args.pass_every == 0:
            spray_active = not spray_active
            readings.append({"epochMillis": now, "plcClockOffsetMillis": 0, "tagPath": "HVOF.Spray_On", "parameter": "spray_active",
                             "subsystemId": None, "partId": None, "value": 1 if spray_active else 0})
        deviating = None
        if args.deviate_every and batch_number % args.deviate_every == 0:
            deviating = random.choice(parameters)
        for parameter in parameters:
            setpoint = parameter["setpoint"]
            spread = max(abs(parameter["nominalMax"] - parameter["nominalMin"]) / 4, 0.01)
            for i in range(args.batch):
                value = random.gauss(setpoint, spread)
                if parameter is deviating and i == args.batch - 1:
                    value = parameter["upperShutdown"] * 1.02 if random.random() < 0.5 else parameter["upperWarning"] * 1.001
                readings.append({"epochMillis": now - (args.batch - i) * 100, "plcClockOffsetMillis": 0,
                                 "tagPath": f"HVOF.{parameter['parameter']}", "parameter": parameter["parameter"],
                                 "subsystemId": None, "partId": None, "value": round(value, 3)})
        status, response = call("POST", f"{args.api}/api/v1/hvof-systems/{args.hvof_system}/readings", token, readings)
        if status == 201:
            deviations = sum(1 for r in response if r.get("band") in ("warning", "shutdown", "WARNING", "SHUTDOWN"))
            print(f"batch {batch_number}: {len(response)} readings stored, {deviations} out of band"
                  + (f", {deviating['parameter']} forced out of band" if deviating else "")
                  + (", spraying" if spray_active else ""))
        else:
            print(f"batch {batch_number}: rejected ({status}): {response}")
        time.sleep(args.interval)


if __name__ == "__main__":
    main()
