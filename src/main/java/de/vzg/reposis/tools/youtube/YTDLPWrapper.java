package de.vzg.reposis.tools.youtube;

import org.springframework.stereotype.Service;

@Service
public class YTDLPWrapper {

    public String downloadAudio(String youtubeUrl, String outputPath, String cookies) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(
                "yt-dlp",
                "-x", // Extract audio
                "--audio-format", "mp3", // Convert to mp3
                "--audio-quality", "256K", // Set audio quality
                "--no-embed-info-json",
                "--no-embed-chapters",
                "--no-embed-metadata",
                "-o", outputPath, // Output path
                youtubeUrl // YouTube URL
            );

            if (cookies != null) {
                processBuilder.command().add(4, "--cookies");
                processBuilder.command().add(5, cookies);
            }

            processBuilder.inheritIO(); // To see the output in the console
            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode == 0) {
                return outputPath; // Return the path to the downloaded file
            } else {
                System.err.println("yt-dlp failed with exit code: " + exitCode);
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
