package es.jorgezarzuelo.eco_backend.track;

import jakarta.persistence.Embeddable;

@Embeddable
public record TrackArtistId(Long trackId, Long artistId) {
}
