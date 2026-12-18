package es.jorgezarzuelo.eco_backend.track;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrackRepository extends JpaRepository<Track, Long> {

    @Query("""
        select count(t) > 0
        from Track t
        join t.credits c
        where lower(t.title) = lower(:title)
          and c.artist.id = :artistId
          and c.role = es.jorgezarzuelo.eco_backend.track.ArtistRole.MAIN
        """)
    boolean existsByTitleAndMainArtistId(@Param("title") String title,@Param("artistId") Long mainArtistId);

}
