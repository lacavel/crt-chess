package com.lacavel.chess.computer.uci;

import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resolves where engine binaries live in the application's install directory and checks whether
 * they are present.
 *
 * <p>The game does <em>not</em> download engines. They are placed into the install directory
 * out-of-band (by the installer's optional components, or manually by the user). This class only
 * answers "where would engine X be?" and "is it actually there?", so the UI can offer only the
 * opponents that are installed.
 *
 * <p>Layout, where {@code <appDir>} is the directory containing the running JAR:
 *
 * <pre>
 *   &lt;appDir&gt;/engines/&lt;engineId&gt;/&lt;binaryFileName&gt;
 * </pre>
 *
 * <p>Because the location is derived from the JAR itself, it works wherever the application is
 * installed (e.g. {@code %LOCALAPPDATA%\Programs\crt-chess} on Windows), and also for source
 * builds with an {@code engines/} folder placed next to the built JAR.
 */
final class EngineCache {

  private static final String ENGINES_SUBDIR = "engines";

  private EngineCache() {}

  /**
   * Resolves the on-disk path an engine's binary should live at (whether or not it currently
   * exists).
   *
   * @param engineId namespacing id, e.g. {@code "stockfish-18"}
   * @param binaryFileName the binary's filename for this platform
   * @return the absolute path the binary should live at
   */
  static Path binaryPath(String engineId, String binaryFileName) {
    return appDir().resolve(ENGINES_SUBDIR).resolve(engineId).resolve(binaryFileName);
  }

  /**
   * Returns true if the engine's binary exists in the install directory.
   *
   * @param engineId the engine id
   * @param binaryFileName the binary filename
   * @return true if the file is present and is a regular file
   */
  static boolean isPresent(String engineId, String binaryFileName) {
    return Files.isRegularFile(binaryPath(engineId, binaryFileName));
  }

  /**
   * Resolves the application directory: the directory containing the running JAR. When running
   * from exploded classes (e.g. from an IDE or {@code mvn exec:java}), this is the classes
   * directory itself. Falls back to the working directory if the location cannot be determined.
   */
  private static Path appDir() {
    try {
      var codeSource = EngineCache.class.getProtectionDomain().getCodeSource();
      if (codeSource != null) {
        Path location = Path.of(codeSource.getLocation().toURI()).toAbsolutePath();
        Path dir = Files.isDirectory(location) ? location : location.getParent();
        if (dir != null) return dir;
      }
    } catch (URISyntaxException | SecurityException | IllegalArgumentException e) {
      // Fall through to the working directory.
    }
    return Path.of("").toAbsolutePath();
  }
}
