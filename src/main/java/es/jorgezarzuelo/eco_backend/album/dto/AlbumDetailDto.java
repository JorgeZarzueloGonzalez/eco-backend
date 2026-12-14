package es.jorgezarzuelo.eco_backend.album.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;
import es.jorgezarzuelo.eco_backend.track.dto.SongSummaryDto;

public record AlbumDetailDto(
        Long id,
        String title,
        int releaseYear,
        ArtistSummaryDto artist,
        List<SongSummaryDto> songs) {
}
