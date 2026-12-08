package com.toursphere.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GeoUtilsTest {

    @Test
    void haversineReturnsZeroForSamePoint() {
        assertThat(GeoUtils.haversineKm(51.4968, -115.9281, 51.4968, -115.9281)).isZero();
    }

    @Test
    void haversineMatchesKnownDistance() {
        // London (51.5074, -0.1278) to Paris (48.8566, 2.3522) is ~343.5 km.
        double distance = GeoUtils.haversineKm(51.5074, -0.1278, 48.8566, 2.3522);
        assertThat(distance).isBetween(340.0, 347.0);
    }

    @Test
    void boundingBoxContainsCentre() {
        double[] box = GeoUtils.boundingBox(40.0, -3.0, 50.0);
        assertThat(box[0]).isLessThan(40.0);
        assertThat(box[1]).isGreaterThan(40.0);
        assertThat(box[2]).isLessThan(-3.0);
        assertThat(box[3]).isGreaterThan(-3.0);
    }

    @Test
    void roundRoundsToPlaces() {
        assertThat(GeoUtils.round(1.23456, 2)).isEqualTo(1.23);
        assertThat(GeoUtils.round(9.999, 1)).isEqualTo(10.0);
    }
}
