package com.comp2042.view;

import javafx.scene.image.Image;

import java.io.InputStream;
import java.net.URL;
import java.util.Objects;

/**
 * Utility for reliably loading images, FXML layouts, stylesheets, and audio
 * from the application classpath across both IDE and packaged JAR environments.
 */
public final class ResourceLoader {

    private ResourceLoader() {
        // Prevent instantiation
    }

    /**
     * Loads a JavaFX {@link Image} from the given classpath resource path.
     *
     * @param resourcePath absolute classpath path starting with '/'
     * @return loaded {@link Image}
     * @throws IllegalArgumentException if the resource cannot be found
     */
    public static Image loadImage(String resourcePath) {
        Objects.requireNonNull(resourcePath, "Resource path must not be null");
        InputStream stream = ResourceLoader.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalArgumentException("Missing image resource: " + resourcePath);
        }
        return new Image(stream);
    }

    /**
     * Resolves a classpath resource to a {@link URL}.
     *
     * @param resourcePath absolute classpath path starting with '/'
     * @return resolved {@link URL}
     * @throws IllegalArgumentException if the resource cannot be found
     */
    public static URL getResourceUrl(String resourcePath) {
        Objects.requireNonNull(resourcePath, "Resource path must not be null");
        URL url = ResourceLoader.class.getResource(resourcePath);
        if (url == null) {
            throw new IllegalArgumentException("Missing resource URL: " + resourcePath);
        }
        return url;
    }

    /**
     * Resolves a classpath resource to its external URL string form.
     *
     * @param resourcePath absolute classpath path starting with '/'
     * @return external form string suitable for CSS or Media loading
     */
    public static String getResourceExternalForm(String resourcePath) {
        return getResourceUrl(resourcePath).toExternalForm();
    }
}
