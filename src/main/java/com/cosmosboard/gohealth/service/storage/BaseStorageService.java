package com.cosmosboard.gohealth.service.storage;

import com.cosmosboard.gohealth.service.MessageSourceService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import java.io.File;
import java.net.URLConnection;
import java.nio.file.Path;
import java.nio.file.Paths;
import static com.cosmosboard.gohealth.util.AppConstants.RESOURCES_PATH;

@Data
public abstract class BaseStorageService {
    protected final MessageSourceService messageSourceService;

    private final Path storagePath;

    private File file = null;

    /**
     * Base storage service constructor.
     *
     * @param storagePath          String
     * @param messageSourceService MessageSourceService
     */
    BaseStorageService(@Value("${app.storage-path}") String storagePath,
                              MessageSourceService messageSourceService) {
        this.storagePath = Paths.get(new ClassPathResource(Paths.get(RESOURCES_PATH, storagePath)
            .toString()).getPath());
        this.messageSourceService = messageSourceService;
    }

    /**
     * Get media type from file mime type.
     *
     * @return MediaType
     */
    public MediaType getMediaType() {
        return MediaType.parseMediaType(getMimeType());
    }

    /**
     * Get file mime type.
     *
     * @return String
     */
    protected String getMimeType() {
        String mimeType = URLConnection.guessContentTypeFromName(file.getName());
        if (mimeType == null) {
            mimeType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        return mimeType;
    }
}
