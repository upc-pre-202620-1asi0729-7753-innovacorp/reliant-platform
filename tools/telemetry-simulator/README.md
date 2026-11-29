# Telemetry simulator

Stand-in for the PLC gateway during demonstrations (US52). It signs in with an operator of the organization,
reads the ACTIVE recipe of the HVOF system and pushes reading batches to `POST /api/v1/hvof-systems/{id}/readings`
every few seconds, including the `recipe_number` and `spray_active` role parameters.

```bash
python simulate.py --api https://reliant-platform-fubjgrh4hvakahgk.westus3-01.azurewebsites.net \
    --email operator@fesa.com.pe --password <password> --hvof-system 1 --interval 2 --deviate-every 6
```

| Option | Default | Effect |
|---|---|---|
| `--recipe` | first ACTIVE recipe | Recipe whose bands drive the simulated values |
| `--controller-recipe` | same as `--recipe` | Recipe number the controller reports; a different number produces a recipe mismatch warning (US56) |
| `--interval` | 2 s | Seconds between batches |
| `--batch` | 5 | Readings per parameter per batch |
| `--deviate-every` | 6 | Every N batches one parameter is pushed into warning/shutdown (opens fault cases and alerts) |
| `--pass-every` | 4 | Every N batches the `spray_active` flag toggles, delimiting passes (US57) |
| `--batches` | 0 (endless) | Stop after N batches |

If the system has no ACTIVE session the platform opens an UNASSIGNED one and keeps the readings until an operator
assigns it with `PATCH /api/v1/spray-sessions/{id}/assignment`.
