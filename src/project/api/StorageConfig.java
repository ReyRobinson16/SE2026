
package project.api;

public class StorageConfig {

    private final String inputSource;
    private final String outputDestination;
    private final char delimiter;

    public StorageConfig(String inputSource,
                         String outputDestination) {
        this(inputSource, outputDestination, ',');
    }

    public StorageConfig(String inputSource,
                         String outputDestination,
                         char delimiter) {
        this.inputSource = inputSource;
        this.outputDestination = outputDestination;
        this.delimiter = delimiter;
    }

    public String getInputSource() {
        return inputSource;
    }

    public String getOutputDestination() {
        return outputDestination;
    }

    public char getDelimiter() {
        return delimiter;
    }
}
