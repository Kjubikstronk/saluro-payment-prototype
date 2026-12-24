package com.saluro.service;

/** Hides a code except for its last block, so a history entry can't be redeemed. */
public final class CodeMask {

    private CodeMask() {
    }

    public static String mask(String code) {
        int lastBlock = code.lastIndexOf('-') + 1;
        return code.substring(0, lastBlock).replaceAll("[^-]", "*") + code.substring(lastBlock);
    }
}
