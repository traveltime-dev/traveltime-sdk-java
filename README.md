# TravelTime JAVA SDK
[![Artifact publish](https://github.com/traveltime-dev/traveltime-sdk-java/actions/workflows/publish-artifact.yaml/badge.svg?branch=master)](https://github.com/traveltime-dev/traveltime-sdk-java/actions/workflows/publish-artifact.yaml)
[![MvnRepository](https://badges.mvnrepository.com/badge/com.traveltime/traveltime-sdk/badge.svg?label=MvnRepository&color=green)](https://mvnrepository.com/artifact/com.traveltime/traveltime-sdk)

<div data-for-docs="intro-1"></div>

This open-source library allows you to access [TravelTime API](https://docs.traveltime.com/overview/introduction) endpoints. TravelTime SDK is published for Java 8.

## Maven, Java package

All annotations are in Java package `com.traveltime.sdk`.
To use annotations, you need to use Maven dependency:

```xml
<dependency>
  <groupId>com.traveltime</groupId>
  <artifactId>traveltime-sdk-java</artifactId>
  <version>${traveltime-sdk-version}</version>
</dependency>
```

## SDK usage

All requests return TravelTime response body.
On invalid request functions will return API error response.
Check individual function documentation or API documentation for information on how to construct it.

### Authentication
In order to authenticate with Travel Time API, you will have to supply the Credentials.

```java
TravelTimeCredentials credentials = new TravelTimeCredentials("YOUR_APP_ID", "YOUR_APP_KEY");
TravelTimeSDK sdk = new TravelTimeSDK(credentials);
```

### [Isochrones (Time Map)](https://traveltime.com/docs/api/reference/isochrones)
Given origin coordinates, find shapes of zones reachable within corresponding travel time.
Find unions/intersections between different searches

Body attributes:
* departure_searches: Searches based on departure times.
  Leave departure location at no earlier than given time. You can define a maximum of 10 searches
* arrival_searches: Searches based on arrival times.
  Arrive at destination location at no later than given time. You can define a maximum of 10 searches
* unions: Define unions of shapes that are results of previously defined searches.
* intersections: Define intersections of shapes that are results of previously defined searches.

```java
DepartureSearch departureSearch1 = DepartureSearch
    .builder()
    .id("Public transport from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(PublicTransport.builder().build())
    .departureTime(Instant.now())
    .travelTime(900)
    .build();

DepartureSearch departureSearch2 = DepartureSearch
    .builder()
    .id("Driving from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(Driving.builder().build())
    .departureTime(Instant.now())
    .travelTime(900)
    .build();

ArrivalSearch arrivalSearch = ArrivalSearch
    .builder()
    .id("Public transport to Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(Driving.builder().build())
    .arrivalTime(Instant.now())
    .travelTime(900)
    .build();

Union union = Union
    .builder()
    .id("Union of driving and public transport")
    .searchId("Public transport from Trafalgar Square")
    .searchId("Driving from Trafalgar Square")
    .build();

Intersection intersection = Intersection
    .builder()
    .id("Intersection of driving and public transport")
    .searchIds(Arrays.asList("Public transport from Trafalgar Square", "Driving from Trafalgar Square"))
    .build();

TimeMapRequest request = TimeMapRequest
    .builder()
    .departureSearches(Arrays.asList(departureSearch1, departureSearch2))
    .arrivalSearch(arrivalSearch)
    .union(union)
    .intersection(intersection)
    .build();

Either<TravelTimeError, TimeMapResponse> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults().size());
} else {
  System.out.println(response.getLeft().getMessage());
}
```
### [Isochrones (Time Map) Fast](https://docs.traveltime.com/api/reference/isochrones-fast)
A very fast version of Isochrone API. However, the request parameters are much more limited.
Find unions/intersections between different searches.

Body attributes:
* arrival_searches: Searches based on arrival times, split into `one_to_many` and `many_to_one`.
* unions: Define unions of shapes that are results of previously defined searches.
* intersections: Define intersections of shapes that are results of previously defined searches.

```java
OneToMany publicTransportSearch = OneToMany
    .builder()
    .id("public transport to Trafalgar Square")
    .arrivalTimePeriod("weekday_morning")
    .transportation(new PublicTransport())
    .coords(new Coordinates(51.507609, -0.128315))
    .travelTime(900)
    .build();

OneToMany drivingSearch = OneToMany
    .builder()
    .id("driving to Trafalgar Square")
    .arrivalTimePeriod("weekday_morning")
    .transportation(new Driving())
    .coords(new Coordinates(51.507609, -0.128315))
    .travelTime(900)
    .build();

ArrivalSearches arrivalSearches = ArrivalSearches
    .builder()
    .oneToMany(Arrays.asList(publicTransportSearch, drivingSearch))
    .manyToOne(Collections.emptyList())
    .build();

Union union = Union
    .builder()
    .id("union of driving and public transport")
    .searchIds(Arrays.asList("public transport to Trafalgar Square", "driving to Trafalgar Square"))
    .build();

Intersection intersection = Intersection
    .builder()
    .id("intersection of driving and public transport")
    .searchIds(Arrays.asList("public transport to Trafalgar Square", "driving to Trafalgar Square"))
    .build();

TimeMapFastRequest request = TimeMapFastRequest
    .builder()
    .arrivalSearches(arrivalSearches)
    .union(union)
    .intersection(intersection)
    .build();

Either<TravelTimeError, TimeMapFastResponse> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().toString());
}
```

### [H3](https://docs.traveltime.com/api/reference/h3)
Travel times to all H3 cells within a catchment area. Returns the min, max and mean travel time for each cell.

Supported resolutions are 4 to 12. The resolution caps the travel time a search may use — see
[limits of resolution and travel time](https://docs.traveltime.com/api/reference/h3#limits-of-resolution-and-traveltime).

Search locations are given either as `Coordinates` or as `H3CentroidCoords`, which uses the centroid of the given H3 cell.

```java
DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("public transport from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(PublicTransport.builder().build())
    .departureTime(Instant.now())
    .travelTime(900)
    .build();

H3Request request = H3Request
    .builder()
    .resolution(8)
    .property(Property.MIN)
    .property(Property.MAX)
    .property(Property.MEAN)
    .departureSearch(departureSearch)
    .build();

Either<TravelTimeError, H3Response> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().toString());
}
```

### [H3 Fast](https://docs.traveltime.com/api/reference/h3-fast)
A very fast version of the H3 endpoint. However, the request parameters are much more limited.

```java
FastSearch fastSearch = FastSearch
    .builder()
    .id("public transport to Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(new PublicTransport())
    .arrivalTimePeriod("weekday_morning")
    .travelTime(900)
    .build();

ArrivalSearches arrivalSearches = ArrivalSearches
    .builder()
    .oneToMany(Arrays.asList(fastSearch))
    .manyToOne(Collections.emptyList())
    .build();

H3FastRequest request = H3FastRequest
    .builder()
    .resolution(8)
    .property(Property.MEAN)
    .arrivalSearches(arrivalSearches)
    .build();

Either<TravelTimeError, H3Response> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().toString());
}
```

### [Geohash](https://docs.traveltime.com/api/reference/geohash)
Travel times to all geohash cells within a catchment area. Returns the min, max and mean travel time for each cell.

Supported resolutions are 4 to 9. The resolution caps the travel time a search may use — see
[limits of resolution and travel time](https://docs.traveltime.com/api/reference/geohash#limits-of-resolution-and-traveltime).

Search locations are given either as `Coordinates` or as `GeohashCentroidCoords`, which uses the centroid of the given geohash cell.

```java
DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("public transport from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(PublicTransport.builder().build())
    .departureTime(Instant.now())
    .travelTime(900)
    .build();

GeohashRequest request = GeohashRequest
    .builder()
    .resolution(6)
    .property(Property.MIN)
    .property(Property.MAX)
    .property(Property.MEAN)
    .departureSearch(departureSearch)
    .build();

Either<TravelTimeError, GeohashResponse> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().toString());
}
```

### [Geohash Fast](https://docs.traveltime.com/api/reference/geohash-fast)
A very fast version of the Geohash endpoint. However, the request parameters are much more limited.

Supported resolutions are 4 to 7 — a narrower range than the `/v4/geohash` endpoint.

```java
FastSearch fastSearch = FastSearch
    .builder()
    .id("public transport to Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .transportation(new PublicTransport())
    .arrivalTimePeriod("weekday_morning")
    .travelTime(900)
    .build();

ArrivalSearches arrivalSearches = ArrivalSearches
    .builder()
    .oneToMany(Arrays.asList(fastSearch))
    .manyToOne(Collections.emptyList())
    .build();

GeohashFastRequest request = GeohashFastRequest
    .builder()
    .resolution(5)
    .property(Property.MEAN)
    .arrivalSearches(arrivalSearches)
    .build();

Either<TravelTimeError, GeohashResponse> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().toString());
}
```

### [Distance Matrix (Time Filter)](https://traveltime.com/docs/api/reference/distance-matrix)
Given origin and destination points filter out points that cannot be reached within specified time limit.
Find out travel times, distances and costs between an origin and up to 2,000 destination points.

Body attributes:
* locations: Locations to use. Each location requires an id and lat/lng values
* departure_searches: Searches based on departure times.
  Leave departure location at no earlier than given time. You can define a maximum of 10 searches
* arrival_searches: Searches based on arrival times.
  Arrive at destination location at no later than given time. You can define a maximum of 10 searches


```java
List<Location> locations = Arrays.asList(
    new Location("London center", new Coordinates(51.508930,-0.131387)),
    new Location("Hyde Park", new Coordinates(51.508824,-0.167093)),
    new Location("ZSL London Zoo", new Coordinates(51.536067,-0.153596))
);

DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("Forward search example")
    .departureLocationId("London center")
    .arrivalLocationIds(Arrays.asList("Hyde Park", "ZSL London Zoo"))
    .transportation(PublicTransport.builder().build())
    .departureTime(Instant.now())
    .travelTime(1800)
    .properties(Arrays.asList(Property.TRAVEL_TIME, Property.DISTANCE, Property.ROUTE))
    .build();

ArrivalSearch arrivalSearch = ArrivalSearch
    .builder()
    .id("Backward search example")
    .departureLocationIds(Arrays.asList("Hyde Park", "ZSL London Zoo"))
    .arrivalLocationId("London center")
    .transportation(PublicTransport.builder().build())
    .arrivalTime(Instant.now())
    .travelTime(900)
    .properties(Arrays.asList(Property.TRAVEL_TIME, Property.DISTANCE, Property.ROUTE, Property.FARES))
    .range(FullRange.builder().enabled(true).maxResults(3).width(600).build())
    .build();

TimeFilterRequest request = TimeFilterRequest
    .builder()
    .locations(locations)
    .arrivalSearch(arrivalSearch)
    .departureSearch(departureSearch)
    .build();
    
Either<TravelTimeError, TimeFilterResponse> response = sdk.send(request);   
    
if(response.isRight()) {
  System.out.println(response.get().getResults().size());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Time Filter (Fast)](https://docs.traveltime.com/api/reference/time-filter-fast)
A very fast version of `Time Filter`. However, the request parameters are much more limited.

```java
List < Location > locations = Arrays.asList(
    new Location("London center", new Coordinates(51.508930, -0.131387)),
    new Location("Hyde Park", new Coordinates(51.508824, -0.167093)),
    new Location("ZSL London Zoo", new Coordinates(51.536067, -0.153596))
);
    
ManyToOne manyToOne = new ManyToOne(
    "arrive-at many-to-one search example",
    "London center",
    Arrays.asList("Hyde Park", "ZSL London Zoo"),
    new PublicTransport(),
    1900,
    "weekday_morning",
    Arrays.asList(Property.TRAVEL_TIME, Property.FARES),
    null
);
    
OneToMany oneToMany = new OneToMany(
    "arrive-at one-to-many search example",
    "London center",
    Arrays.asList("Hyde Park", "ZSL London Zoo"),
    new PublicTransport(),
    1900,
    "weekday_morning",
    Arrays.asList(Property.TRAVEL_TIME, Property.FARES),
    null
);
    
ArrivalSearches arrivalSearches = new ArrivalSearches(
    Arrays.asList(manyToOne),
    Arrays.asList(oneToMany)
);
    
TimeFilterFastRequest request = TimeFilterFastRequest
    .builder()
    .locations(locations)
    .arrivalSearches(arrivalSearches)
    .build();
    
Either < TravelTimeError, TimeFilterFastResponse > response = sdk.send(request);
    
if (response.isRight()) {
  System.out.println(response.get().getResults().size());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Time Filter Fast (Proto)](https://docs.traveltime.com/api/reference/travel-time-distance-matrix-proto)
A fast version of time filter communicating using [protocol buffers](https://github.com/protocolbuffers/protobuf).

Body attributes:
* origin: Origin point;
* destination: Destination points. There is no fixed limit on the number of destinations; a request can be up to 10MB (around 2 million locations);
* transportation: Transportation type and transportation details;
* travelTime: Time limit;
* country: Return the results that are within the specified country;
* requestType: MANY_TO_ONE(single arrival location and multiple departure locations) or ONE_TO_MANY (single departure location and multiple arrival locations).
* withDistance: Specifies if distance also should be returned.
* snapping: Specifies snapping parameters. (optional)

```java
TimeFilterFastProtoRequest request = TimeFilterFastProtoRequest
    .builder()
    .originCoordinate(new Coordinates(51.425709, -0.122061))
    .destinationCoordinates(Collections.singletonList(new Coordinates(51.348605, -0.314783)))
    .transportation(Transportation.Modes.DRIVING_FERRY)
    .travelTime(7200)
    .country(Countries.NETHERLANDS)
    .requestType(RequestType.ONE_TO_MANY)
    .withDistance(false)
    .snapping(Snapping
        .builder()
        .penalty(Snapping.SnapPenalty.ENABLED)
        .acceptRoads(Snapping.AcceptRoads.ANY_DRIVABLE)
        .build()
    )
    .build();

Either<TravelTimeError, TimeFilterFastProtoResponse> response = sdk.sendProto(request);

if(response.isRight()) {
  System.out.println(response.get().getTravelTimes());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

The responses are in the form of a list where each position denotes either a
travel time (in seconds) of a journey, or if negative that the journey from the
origin to the destination point is impossible.

### Geohash Fast (Proto)
A fast version of geohash-based travel time search communicating using [protocol buffers](https://github.com/protocolbuffers/protobuf).
Returns geohash cell IDs reachable within specified travel time along with min, max, and mean travel times for each cell.

Body attributes:
* originCoordinate: Origin point;
* transportation: Transportation type;
* travelTime: Time limit;
* resolution: Geohash resolution, 4 to 7;
* country: Return the results that are within the specified country;
* requestType: MANY_TO_ONE or ONE_TO_MANY;
* properties: Travel time statistics to return. All three are returned when left unset;
* removeWaterBodies: When false, returned cells may cover large lakes, wide rivers and seas. Defaults to true.

```java
GeohashFastProtoRequest request = GeohashFastProtoRequest
    .builder()
    .originCoordinate(new Coordinates(51.425709, -0.122061))
    .transportation(Transportation.Modes.DRIVING_FERRY)
    .travelTime(1800)
    .resolution(6)
    .country(Countries.UNITED_KINGDOM)
    .requestType(RequestType.ONE_TO_MANY)
    .build();

Either<TravelTimeError, GeohashFastProtoResponse> response = sdk.sendProto(request);

if(response.isRight()) {
  System.out.println(response.get().getIds());
  System.out.println(response.get().getMinTravelTimes());
  System.out.println(response.get().getMaxTravelTimes());
  System.out.println(response.get().getMeanTravelTimes());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### H3 Fast (Proto)
A fast version of H3-based travel time search communicating using [protocol buffers](https://github.com/protocolbuffers/protobuf).
Returns H3 cell IDs reachable within specified travel time along with min, max, and mean travel times for each cell.
Cell IDs come back in the same hex form the `/v4/h3` endpoint returns, for example `87194ad14ffffff`.

Body attributes:
* originCoordinate: Origin point;
* transportation: Transportation type;
* travelTime: Time limit;
* resolution: H3 resolution, 4 to 12;
* country: Return the results that are within the specified country;
* requestType: MANY_TO_ONE or ONE_TO_MANY;
* properties: Travel time statistics to return. All three are returned when left unset;
* removeWaterBodies: When false, returned cells may cover large lakes, wide rivers and seas. Defaults to true.

```java
H3FastProtoRequest request = H3FastProtoRequest
    .builder()
    .originCoordinate(new Coordinates(51.425709, -0.122061))
    .transportation(Transportation.Modes.DRIVING_FERRY)
    .travelTime(1800)
    .resolution(7)
    .country(Countries.UNITED_KINGDOM)
    .requestType(RequestType.ONE_TO_MANY)
    .build();

Either<TravelTimeError, H3FastProtoResponse> response = sdk.sendProto(request);

if(response.isRight()) {
  System.out.println(response.get().getIds());
  System.out.println(response.get().getMinTravelTimes());
  System.out.println(response.get().getMaxTravelTimes());
  System.out.println(response.get().getMeanTravelTimes());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Routes](https://traveltime.com/docs/api/reference/routes)
Returns routing information between source and destinations.

Body attributes:
* locations: Locations to use. Each location requires an id and lat/lng values
* departure_searches: Searches based on departure times.
  Leave departure location at no earlier than given time. You can define a maximum of 10 searches
* arrival_searches: Searches based on arrival times.
  Arrive at destination location at no later than given time. You can define a maximum of 10 searches
  
```java
List<Location> locations = Arrays.asList(
    new Location("London center", new Coordinates(51.508930,-0.131387)),
    new Location("Hyde Park", new Coordinates(51.508824,-0.167093)),
    new Location("ZSL London Zoo", new Coordinates(51.536067,-0.153596))
);

DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("Departure search example")
    .departureLocationId("London center")
    .arrivalLocationIds(Arrays.asList("Hyde Park", "ZSL London Zoo"))
    .transportation(Driving.builder().build())
    .departureTime(Instant.now())
    .properties(Arrays.asList(Property.TRAVEL_TIME, Property.DISTANCE, Property.ROUTE, Property.H3))
    .h3(H3Params.builder().resolution(9).build())
    .build();
    
ArrivalSearch arrivalSearch = ArrivalSearch
    .builder()
    .id("Arrival search example")
    .arrivalLocationId("London center")
    .departureLocationIds(Arrays.asList("Hyde Park", "ZSL London Zoo"))
    .transportation(PublicTransport.builder().build())
    .arrivalTime(Instant.now())
    .properties(Arrays.asList(Property.TRAVEL_TIME, Property.DISTANCE, Property.ROUTE, Property.FARES))
    .range(FullRange.builder().enabled(true).maxResults(3).width(1800).build())
    .build();

RoutesRequest request = RoutesRequest
    .builder()
    .locations(locations)
    .arrivalSearch(arrivalSearch)
    .departureSearch(departureSearch)
    .build();
    
Either<TravelTimeError, RoutesResponse> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getResults().size());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Geocoding (Search)](https://traveltime.com/docs/api/reference/geocoding-search)
Match a query string to geographic coordinates.

Body attributes:
* query: A query to geocode. Can be an address, a postcode or a venue.
* within_country: Only return the results that are within the specified country.
  If no results are found it will return the country itself. Format:ISO 3166-1 alpha-2 or alpha-3

```java
GeocodingRequest request = GeocodingRequest
    .builder()
    .query("Geneva")
    .withinCountries(Arrays.asList("CH", "DE"))
    .limit(1)
    .build();

Either<TravelTimeError, GeocodingResponse> response = sdk.send(request);
    
if(response.isRight()) {
  System.out.println(response.get());
} else {
  System.out.println(response.getLeft().getMessage());
}
```
### [Reverse Geocoding](https://docs.traveltime.com/api/reference/geocoding-reverse)
Match a latitude, longitude pair to an address.

```java
ReverseGeocodingRequest request = ReverseGeocodingRequest
    .builder()
    .coordinates(new Coordinates(51.507281, -0.132120))
    .build();

Either < TravelTimeError, GeocodingResponse > response = sdk.send(request);

if (response.isRight()) {
  System.out.println(response.get().getFeatures());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Time Filter (Postcodes)](https://docs.traveltime.com/api/reference/postcode-search)
Find reachable postcodes from origin (or to destination) and get statistics about such postcodes.

```java
DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("public transport from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .departureTime(Instant.now())
    .travelTime(1800)
    .transportation(PublicTransport.builder().build())
    .properties(Arrays.asList(Property.TRAVEL_TIME, Property.DISTANCE))
    .build();

ArrivalSearch arrivalSearch = ArrivalSearch
    .builder()
    .id("public transport to Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .arrivalTime(Instant.now())
    .travelTime(1800)
    .transportation(PublicTransport.builder().build())
    .properties(Arrays.asList(Property.TRAVEL_TIME, Property.DISTANCE))
    .build();

TimeFilterPostcodesRequest request = TimeFilterPostcodesRequest
    .builder()
    .arrivalSearches(Arrays.asList(arrivalSearch))
    .departureSearches(Arrays.asList(departureSearch))
    .build();

Either < TravelTimeError, TimeFilterPostcodesResponse > response = sdk.send(request);

if (response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Time Filter (Postcode Districts)](https://docs.traveltime.com/api/reference/postcode-district-filter)
Find reachable postcodes from origin (or to destination) and get statistics about such postcodes. Currently only supports United Kingdom.

```java
DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("public transport from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .departureTime(Instant.now())
    .travelTime(1800)
    .transportation(PublicTransport.builder().build())
    .reachablePostcodesThreshold(0.1)
    .properties(Arrays.asList(Property.COVERAGE, Property.TRAVEL_TIME_ALL, Property.TRAVEL_TIME_REACHABLE))
    .build();

ArrivalSearch arrivalSearch = ArrivalSearch
    .builder()
    .id("public transport to Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .arrivalTime(Instant.now())
    .travelTime(1800)
    .transportation(PublicTransport.builder().build())
    .reachablePostcodesThreshold(0.1)
    .properties(Arrays.asList(Property.COVERAGE, Property.TRAVEL_TIME_ALL, Property.TRAVEL_TIME_REACHABLE))
    .build();

TimeFilterDistrictsRequest request = TimeFilterDistrictsRequest
    .builder()
    .arrivalSearches(Arrays.asList(arrivalSearch))
    .departureSearches(Arrays.asList(departureSearch))
    .build();

Either < TravelTimeError, TimeFilterDistrictsResponse > response = sdk.send(request);

if (response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Time Filter (Postcode Sectors)](https://docs.traveltime.com/api/reference/postcode-sector-filter)
Find sectors that have a certain coverage from origin (or to destination) and get statistics about postcodes within such sectors.

```java
DepartureSearch departureSearch = DepartureSearch
    .builder()
    .id("public transport from Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .departureTime(Instant.now())
    .travelTime(1800)
    .transportation(PublicTransport.builder().build())
    .reachablePostcodesThreshold(0.1)
    .properties(Arrays.asList(Property.COVERAGE, Property.TRAVEL_TIME_ALL, Property.TRAVEL_TIME_REACHABLE))
    .build();

ArrivalSearch arrivalSearch = ArrivalSearch
    .builder()
    .id("public transport to Trafalgar Square")
    .coords(new Coordinates(51.507609, -0.128315))
    .arrivalTime(Instant.now())
    .travelTime(1800)
    .transportation(PublicTransport.builder().build())
    .reachablePostcodesThreshold(0.1)
    .properties(Arrays.asList(Property.COVERAGE, Property.TRAVEL_TIME_ALL, Property.TRAVEL_TIME_REACHABLE))
    .build();

TimeFilterSectorsRequest request = TimeFilterSectorsRequest
    .builder()
    .arrivalSearches(Arrays.asList(arrivalSearch))
    .departureSearches(Arrays.asList(departureSearch))
    .build();

Either < TravelTimeError, TimeFilterSectorsResponse > response = sdk.send(request);

if (response.isRight()) {
  System.out.println(response.get().getResults());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Map Info](https://traveltime.com/docs/api/reference/map-info)
Get information about currently supported countries and find out what points supported by the api.

```java
MapInfoRequest request = new MapInfoRequest();

Either<TravelTimeError, MapInfoResponse> response = sdk.send(request);

if(response.isRight()) {
  System.out.println(response.get().getMaps().size());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### [Supported Locations](https://docs.traveltime.com/api/reference/supported-locations)
Find out what points are supported by the api.

```java
List < Location > locations = Arrays.asList(
  new Location("Kaunas", new Coordinates(54.900008, 23.957734)),
  new Location("London", new Coordinates(51.506756, -0.128050)),
  new Location("Bangkok", new Coordinates(13.761866, 100.544818)),
  new Location("Lisbon", new Coordinates(38.721869, -9.138549))
);

SupportedLocationsRequest request = SupportedLocationsRequest
    .builder()
    .locations(locations)
    .build();

Either < TravelTimeError, SupportedLocationsResponse > response = sdk.send(request);

if (response.isRight()) {
  System.out.println(response.get().getLocations());
} else {
  System.out.println(response.getLeft().getMessage());
}
```

### Passing custom parameters 
In order to pass custom parameters, you will have to create TravelTimeSDK builder.

```java
TravelTimeCredentials credentials = new TravelTimeCredentials("APP_ID", "API_KEY");

URI baseUri = URI.create("BASE_URI");

OkHttpClient client = new OkHttpClient
  .Builder()
  .callTimeout(120, TimeUnit.SECONDS)  
  .build();

TravelTimeSDK sdk = TravelTimeSDK
  .builder()
  .baseUri(baseUri)
  .credentials(credentials)
  .client(client)
  .build();
```

### Identifying your application (optional)
You can add a product name, and its version if it has one, when initializing the SDK. The SDK sends them ahead of its
own `User-Agent`, as in `RoutePlanner/2.3.1 TravelTime-Java-SDK/2.8.0`. This isn't required and doesn't change
how the SDK works, but it can help the diagnostic process if you ever contact our support team.

```java
TravelTimeSDK sdk = TravelTimeSDK
  .builder()
  .credentials(credentials)
  .appInfo("RoutePlanner", "2.3.1") // or .appInfo("RoutePlanner") without a version
  .build();
```

Name and version can't contain spaces; letters, digits and `` !#$%&'*+-.^_`|~ `` are allowed.

## Development

We use Maven as a build automation tool in this project.

To run unit tests you can execute:

```shell
mvn test
```

Please note that you will need to export some valid credentials as environment variables in your shell to make tests work:

```shell
export APP_ID="..."
export API_KEY="..."
```

## Support

If you have problems, please write an issue or contact us by writing to support@traveltime.com
