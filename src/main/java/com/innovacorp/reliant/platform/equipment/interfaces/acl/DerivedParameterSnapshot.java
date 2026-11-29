package com.innovacorp.reliant.platform.equipment.interfaces.acl;

/** Primitive snapshot of a recipe's derived parameter, exposed through the Equipment ACL facade. */
public record DerivedParameterSnapshot(String name, String leftParameter, String operator, String rightParameter, String unitSymbol) {
}
