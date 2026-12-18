package es.jorgezarzuelo.eco_backend.track;

import java.util.ArrayList;
import java.util.List;

import es.jorgezarzuelo.eco_backend.album.Album;
import es.jorgezarzuelo.eco_backend.artist.Artist;
import es.jorgezarzuelo.eco_backend.common.Auditable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.FetchType; // <- importante

@Entity
@Table(name = "track")
public class Track extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private Integer trackNumber;
    private Integer discNumber;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds; // Duration in seconds
    private String filePath;
    private String artistCreditRaw;
    
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "album_id", nullable = false)
    private Album album;

    @OneToMany(mappedBy = "track", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<TrackArtist> credits = new ArrayList<>();

    public Track() {
    }

    public void addArtist(Artist artist, ArtistRole role){
        this.credits.add(new TrackArtist(this, artist, role, this.credits.size()));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getTrackNumber() {
        return trackNumber;
    }

    public void setTrackNumber(Integer trackNumber) {
        this.trackNumber = trackNumber;
    }

    public Integer getDiscNumber() {
        return discNumber;
    }

    public void setDiscNumber(Integer discNumber) {
        this.discNumber = discNumber;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(int durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getArtistCreditRaw() {
        return artistCreditRaw;
    }

    public void setArtistCreditRaw(String artistCreditRaw) {
        this.artistCreditRaw = artistCreditRaw;
    }

    public Album getAlbum() {
        return album;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    public List<TrackArtist> getCredits() {
        return credits;
    }

    

}
