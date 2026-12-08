package com.traveltime.sdk;

import com.traveltime.sdk.auth.TravelTimeCredentials;
import com.traveltime.sdk.dto.common.Coordinates;
import com.traveltime.sdk.dto.requests.GeohashFastProtoRequest;
import com.traveltime.sdk.dto.requests.MapInfoRequest;
import com.traveltime.sdk.dto.requests.proto.Country;
import com.traveltime.sdk.dto.requests.proto.RequestType;
import com.traveltime.sdk.dto.requests.proto.Transportation;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.OkHttpClient;
import org.junit.Assert;
import org.junit.Test;

/** Runs offline: the client records each request's User-Agent and fails the call instead of sending it. */
public class AppInfoTest {
    private final List<String> userAgents = new ArrayList<>();
    private final OkHttpClient capturingClient = new OkHttpClient.Builder()
            .addInterceptor(chain -> {
                userAgents.add(chain.request().header("User-Agent"));
                throw new IOException("captured, not sent");
            })
            .build();

    private TravelTimeSDK.TravelTimeSDKBuilder sdk() {
        return TravelTimeSDK.builder()
                .credentials(new TravelTimeCredentials("id", "key"))
                .client(capturingClient);
    }

    @Test
    public void shouldSendOnlySdkProductTokenWithoutAppInfo() {
        sdk().build().send(new MapInfoRequest());

        // Tests run from classes, not the jar, so the SDK version is usually absent.
        Assert.assertTrue(userAgents.get(0), userAgents.get(0).matches("TravelTime-Java-SDK(/[^ ]+)?"));
    }

    @Test
    public void shouldPutAppInfoBeforeSdkUserAgentInJsonRequests() {
        sdk().build().send(new MapInfoRequest());
        sdk().appInfo("RoutePlanner", "2.3.1").build().send(new MapInfoRequest());

        Assert.assertEquals("RoutePlanner/2.3.1 " + userAgents.get(0), userAgents.get(1));
    }

    @Test
    public void shouldSendAppNameWithoutVersion() {
        sdk().build().send(new MapInfoRequest());
        sdk().appInfo("RoutePlanner").build().send(new MapInfoRequest());

        Assert.assertEquals("RoutePlanner " + userAgents.get(0), userAgents.get(1));
    }

    @Test
    public void shouldPutAppInfoBeforeSdkUserAgentInProtoRequests() {
        sdk().build().sendProto(protoRequest());
        sdk().appInfo("RoutePlanner", "2.3.1").build().sendProto(protoRequest());

        Assert.assertEquals("RoutePlanner/2.3.1 " + userAgents.get(0), userAgents.get(1));
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectNameWithSpaces() {
        TravelTimeSDK.builder().appInfo("Route Planner", "2.3.1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectMissingVersion() {
        TravelTimeSDK.builder().appInfo("RoutePlanner", null);
    }

    private GeohashFastProtoRequest protoRequest() {
        return GeohashFastProtoRequest.builder()
                .originCoordinate(new Coordinates(51.507609, -0.128315))
                .transportation(Transportation.Modes.DRIVING_FERRY)
                .travelTime(900)
                .resolution(6)
                .country(new Country.Custom("uk"))
                .requestType(RequestType.ONE_TO_MANY)
                .build();
    }
}
