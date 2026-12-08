package com.traveltime.sdk.utils;

public class Version {
    private static final String PRODUCT = "TravelTime-Java-SDK";

    private Version() {
        throw new IllegalStateException("Utility class");
    }

    public static String getVersion() {
        return Version.class.getPackage().getImplementationVersion();
    }

    /**
     * The SDK's User-Agent product token, e.g. {@code TravelTime-Java-SDK/2.8.0}. Outside a packaged
     * jar there is no version to report, so the token is the product name alone.
     */
    public static String getUserAgent() {
        String version = getVersion();
        return version == null ? PRODUCT : PRODUCT + "/" + version;
    }
}
