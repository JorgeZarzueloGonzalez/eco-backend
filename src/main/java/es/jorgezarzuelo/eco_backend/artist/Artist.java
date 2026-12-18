package es.jorgezarzuelo.eco_backend.artist;

import java.util.ArrayList;
import java.util.List;

import es.jorgezarzuelo.eco_backend.album.Album;
import es.jorgezarzuelo.eco_backend.common.Auditable;
import es.jorgezarzuelo.eco_backend.track.TrackArtist;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "artist", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "name" })
})
public class Artist extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    @OneToMany(mappedBy = "artist", fetch = FetchType.LAZY)
    private List<TrackArtist> credits = new ArrayList<>();
    @OneToMany(mappedBy = "artist", fetch = FetchType.LAZY)
    private List<Album> albums = new ArrayList<>();

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Album> getAlbums() {
        return albums;
    }

    public void setAlbums(List<Album> albums) {
        this.albums = albums;
    }

    public void addAlbum(Album album) {
        this.albums.add(album);
    }

    public List<TrackArtist> getCredits() {
        return credits;
    }

    public void setCredits(List<TrackArtist> credits) {
        this.credits = credits;
    }

}
