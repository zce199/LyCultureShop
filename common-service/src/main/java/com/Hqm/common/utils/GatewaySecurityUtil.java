package com.Hqm.common.utils;

public class GatewaySecurityUtil {

    private static final String GATEWAY_INTERNAL_HEADER = "true";

    public boolean isValidGatewayRequest(String gatewayHeader) {
        return GATEWAY_INTERNAL_HEADER.equals(gatewayHeader);
    }
}
