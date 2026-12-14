package es.jorgezarzuelo.eco_backend.track;

import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;

import es.jorgezarzuelo.eco_backend.album.Album;
import es.jorgezarzuelo.eco_backend.album.AlbumService;
import es.jorgezarzuelo.eco_backend.album.dto.AlbumSummaryDto;
import es.jorgezarzuelo.eco_backend.artist.Artist;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;
import es.jorgezarzuelo.eco_backend.common.EcoProperties;
import es.jorgezarzuelo.eco_backend.common.ResourceNotFoundException;
import es.jorgezarzuelo.eco_backend.track.dto.SongDetailDto;
import es.jorgezarzuelo.eco_backend.track.dto.SongListDto;

@Service
public class SongService {

    private final SongRepository songRepository;
    private final AlbumService albumService;
    private final EcoProperties ecoProperties;

    public SongService(SongRepository songRepository, AlbumService albumService, EcoProperties ecoProperties) {
        this.songRepository = songRepository;
        this.albumService = albumService;
        this.ecoProperties = ecoProperties;
    }

    public List<SongListDto> getAllSongs() {
        return songRepository.findAll().stream()
                .map(song -> new SongListDto(song.getId(), song.getTitle(), mapToArtistsSummary(song.getArtists())))
                .toList();
    }

    public SongDetailDto getSongById(Long id) {
        Song song = songRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Song", id));
        return new SongDetailDto(song.getId(), song.getTitle(), mapToArtistsSummary(song.getArtists()),
                mapToAlbumSummary(song.getAlbum()), song.getDuration());
    }

    public Path getAudioPath(Long id) {
        Song song = songRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Song", id));
        return ecoProperties.storage().library().resolve(song.getFilePath());
    }

    public byte[] getSongCover(Long id) throws Exception {
        Song song = songRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Song", id));
        Album album = song.getAlbum();
        if (album == null || album.getCoverFilePath() == null) {
            throw new ResourceNotFoundException("Cover of Song", id);
        }
        return albumService.getAlbumCover(album.getId());
    }

    private List<ArtistSummaryDto> mapToArtistsSummary(List<Artist> artists) {
        return artists.stream()
                .map(artist -> new ArtistSummaryDto(artist.getId(), artist.getName()))
                .toList();
    }

    private AlbumSummaryDto mapToAlbumSummary(Album album) {
        return new AlbumSummaryDto(album.getId(), album.getTitle(), album.getReleaseYear(),
                new ArtistSummaryDto(album.getArtist().getId(), album.getArtist().getName()));
    }
}
