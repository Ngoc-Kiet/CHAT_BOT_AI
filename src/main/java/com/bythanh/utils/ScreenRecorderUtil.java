package com.bythanh.utils;

import org.monte.media.Format;
import org.monte.media.FormatKeys.MediaType;
import org.monte.media.Registry;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;

import java.awt.*;
import java.io.File;
import java.io.IOException;

import static org.monte.media.FormatKeys.*;
import static org.monte.media.VideoFormatKeys.*;

public class ScreenRecorderUtil extends ScreenRecorder {
    private static final ThreadLocal<ScreenRecorder> screenRecorderThreadLocal = new ThreadLocal<>();
    public String name;

    public ScreenRecorderUtil(GraphicsConfiguration cfg, Rectangle captureArea, Format fileFormat,
                              Format screenFormat, Format mouseFormat, Format audioFormat, File movieFolder, String name)
            throws IOException, AWTException {
        super(cfg, captureArea, fileFormat, screenFormat, mouseFormat, audioFormat, movieFolder);
        this.name = name;
    }

    @Override
    protected File createMovieFile(Format fileFormat) throws IOException {
        if (!movieFolder.exists()) {
            movieFolder.mkdirs();
        } else if (!movieFolder.isDirectory()) {
            throw new IOException("\"" + movieFolder + "\" is not a directory.");
        }
        return new File(movieFolder, name + "." + Registry.getInstance().getExtension(fileFormat));
    }

    public static File startRecord(String methodName) {
        try {
            // Check if headless or running in a headless CI environment
            if (GraphicsEnvironment.isHeadless()) {
                System.out.println("Headless environment detected. Skipping screen recording.");
                return null;
            }

            File file = new File("./recordings/");
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            int width = screenSize.width;
            int height = screenSize.height;

            Rectangle captureSize = new Rectangle(0, 0, width, height);

            GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();

            ScreenRecorder recorder = new ScreenRecorderUtil(gc, captureSize,
                    new Format(MediaTypeKey, MediaType.FILE, MimeTypeKey, MIME_AVI),
                    new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE, DepthKey, 24, FrameRateKey,
                            Rational.valueOf(15), QualityKey, 1.0f, KeyFrameIntervalKey, 15 * 60),
                    new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, "black", FrameRateKey, Rational.valueOf(30)),
                    null, file, methodName);
            
            recorder.start();
            screenRecorderThreadLocal.set(recorder);
            return new File(file, methodName + ".avi");
        } catch (HeadlessException e) {
            System.out.println("HeadlessException detected. Skipping screen recording.");
        } catch (Exception e) {
            System.err.println("Failed to start screen recording: " + e.getMessage());
        }
        return null;
    }

    public static void stopRecord() {
        try {
            ScreenRecorder recorder = screenRecorderThreadLocal.get();
            if (recorder != null) {
                recorder.stop();
                screenRecorderThreadLocal.remove();
            }
        } catch (Exception e) {
            System.err.println("Failed to stop screen recording: " + e.getMessage());
        }
    }

    private static String getFfmpegPath() {
        String[] commonPaths = {
            "ffmpeg",
            "/opt/homebrew/bin/ffmpeg",
            "/usr/local/bin/ffmpeg",
            "/usr/bin/ffmpeg"
        };
        for (String path : commonPaths) {
            try {
                Process p = new ProcessBuilder(path, "-version").start();
                p.destroy();
                return path;
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public static File convertAviToMp4(File aviFile) {
        if (aviFile == null || !aviFile.exists()) {
            return null;
        }

        String ffmpegPath = getFfmpegPath();
        if (ffmpegPath == null) {
            System.err.println("ffmpeg is not installed or not found in common paths. Skipping AVI to MP4 conversion.");
            return null;
        }

        String aviPath = aviFile.getAbsolutePath();
        String mp4Path = aviPath.substring(0, aviPath.lastIndexOf('.')) + ".mp4";
        File mp4File = new File(mp4Path);

        // Command: ffmpeg -y -i input.avi -pix_fmt yuv420p -vcodec libx264 -preset ultrafast output.mp4
        ProcessBuilder pb = new ProcessBuilder(
                ffmpegPath, "-y", "-i", aviPath, "-pix_fmt", "yuv420p", "-vcodec", "libx264", "-preset", "ultrafast", mp4Path
        );

        try {
            System.out.println("Converting video from AVI to MP4: " + aviPath);
            Process process = pb.start();
            boolean finished = process.waitFor(15, java.util.concurrent.TimeUnit.SECONDS);
            if (finished && process.exitValue() == 0) {
                System.out.println("Video conversion successful: " + mp4Path);
                return mp4File;
            } else {
                System.err.println("Video conversion failed or timed out.");
                if (!finished) {
                    process.destroyForcibly();
                }
            }
        } catch (Exception e) {
            System.err.println("Error running ffmpeg for video conversion: " + e.getMessage());
        }
        return null;
    }
}
