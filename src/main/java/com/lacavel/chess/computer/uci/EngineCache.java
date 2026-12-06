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
 * <p>Install layout:
 *
 * <pre>
 *   &lt;installDir&gt;/
 *     crt-chess.exe        (launcher)
 *     app/crt-chess.jar
 *     runtime/
 *     engines/&lt;engineId&gt;/&lt;binaryFileName&gt;   (optional component)
 * </pre>
 *
 * <p>{@code <installDir>} is the parent of the directory containing the running JAR, so the
 * engines sit beside the launcher rather than inside {@code app/}. Because the location is derived
 * from the JAR itself, it works wherever the application is installed (e.g. {@code
 * %LOCALAPPDATA%\Programs\crt-chess} on Windows). For a source build whose JAR is in {@code
 * target/}, this resolves to {@code engines/} in the project root.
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
    return installDir().resolve(ENGINES_SUBDIR).resolve(engineId).resolve(binaryFileName);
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
   * Resolves the install directory: the parent of the directory containing the running JAR. Falls
   * back to the working directory if the location cannot be determined.
   */
  private static Path installDir() {
    Path jarDir = jarDir();
    if (jarDir != null && jarDir.getParent() != null) return jarDir.getParent();
    return Path.of("").toAbsolutePath();
  }

  /**
   * Resolves the directory containing the running JAR, or the classes directory itself when
   * running from exploded classes. Returns {@code null} if it cannot be determined.
   */
  private static Path jarDir() {
    try {
      var codeSource = EngineCache.class.getProtectionDomain().getCodeSource();
      if (codeSource == null) return null;
      Path location = Path.of(codeSource.getLocation().toURI()).toAbsolutePath();
      return Files.isDirectory(location) ? location : location.getParent();
    } catch (URISyntaxException | SecurityException | IllegalArgumentException e) {
      return null;
    }
  }
}
