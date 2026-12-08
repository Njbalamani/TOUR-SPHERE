package com.toursphere.destination;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    Optional<Destination> findBySlugAndActiveTrue(String slug);

    Optional<Destination> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Destination> findByActiveTrue(Pageable pageable);

    List<Destination> findByActiveTrue();

    long countByActiveTrue();

    List<Destination> findTop6ByActiveTrueAndFeaturedTrueOrderByAverageRatingDesc();

    @Query("""
            select d from Destination d
            where d.active = true
              and (:q = '' or lower(d.name) like lower(concat('%', :q, '%'))
                   or lower(coalesce(d.summary, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(d.region, '')) like lower(concat('%', :q, '%'))
                   or lower(coalesce(d.country, '')) like lower(concat('%', :q, '%')))
              and (:categoryId = -1 or d.category.id = :categoryId)
            """)
    Page<Destination> search(@Param("q") String q,
                             @Param("categoryId") Long categoryId,
                             Pageable pageable);

    @Query("""
            select d from Destination d
            where d.active = true
              and d.latitude between :minLat and :maxLat
              and d.longitude between :minLng and :maxLng
            """)
    List<Destination> findWithinBoundingBox(@Param("minLat") double minLat,
                                            @Param("maxLat") double maxLat,
                                            @Param("minLng") double minLng,
                                            @Param("maxLng") double maxLng);

    /**
     * PostGIS-indexed radius pre-filter (requires a spatial `geom` column with a GIST index,
     * created by the PostgreSQL migration). Only executed when toursphere.geo.provider=postgis.
     */
    @Query(value = """
            select d.id from destinations d
            where d.active = true
              and ST_DWithin(
                    d.geom::geography,
                    ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
                    :radiusMeters)
            """, nativeQuery = true)
    List<Long> findIdsWithinPostgisRadius(@Param("lat") double lat,
                                          @Param("lng") double lng,
                                          @Param("radiusMeters") double radiusMeters);
}
