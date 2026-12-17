package es.jorgezarzuelo.eco_backend.importer;

import java.io.BufferedReader;
import java.io.InputStreamReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import es.jorgezarzuelo.eco_backend.common.EcoProperties;

@Service
public class YoutubeDownloadService {

    private final MusicProcessorService proccesor;
    private final EcoProperties ecoProperties;
    private static final Logger log = LoggerFactory.getLogger(YoutubeDownloadService.class);

    public YoutubeDownloadService(MusicProcessorService proccesor, EcoProperties ecoProperties) {
        this.proccesor = proccesor;
        this.ecoProperties = ecoProperties;
    }


    public String downloadMp3(String url) throws Exception {

        // -x --audio-format mp3 --embed-metadata --embed-thumbnail
        ProcessBuilder builder = new ProcessBuilder(
                "yt-dlp",
                "-f", "bestaudio",
                "-x",
                "--audio-format", "mp3",
                "--audio-quality", "0",
                "--embed-metadata",
                "--embed-thumbnail",
                "--download-archive", ecoProperties.storage().raw().toString() + "/downloaded.txt",
                "--yes-playlist",
                "--convert-thumbnails", "jpg",
                "-o", ecoProperties.storage().raw().toString() + "/%(title)s.%(ext)s",
                url);

        builder.redirectErrorStream(true);

        Process process = builder.start();

        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

        String line;
        while ((line = reader.readLine()) != null) {
            log.debug("yt-dlp: {}", line);
        }

        int exitCode = process.waitFor();

        if (exitCode != 0) {
            throw new RuntimeException("Error downloading from YouTube");
        }

        proccesor.processFolder();

        return "Download completed";
    }
}
