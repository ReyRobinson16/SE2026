
package project.checkpointtests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import project.api.JobConfig;
import project.api.UserComputeEngineAPIImpl;
import project.api.MultiThreadedUserComputeEngineAPIImpl;

public class DelimiterTest {

    @TempDir
    Path tempDir;

    @Test
    public void testCustomDelimiter() throws IOException {

        Path input = tempDir.resolve("input.txt");
        Path output = tempDir.resolve("output.txt");

        Files.writeString(input, "5,10,15");

        UserComputeEngineAPIImpl engine =
                new UserComputeEngineAPIImpl();

        JobConfig config = new JobConfig(
                input.toString(), output.toString(), ';');

        String status = engine.startJob(config);

        Assertions.assertEquals("Job completed", status);

        String result = Files.readString(output);

        Assertions.assertEquals(3, result.split(";").length);
    }

    @Test
    public void testMultiThreadedDelimiter() throws IOException {

        Path input = tempDir.resolve("input.txt");
        Path output = tempDir.resolve("output.txt");

        Files.writeString(input, "5,10,15");

        MultiThreadedUserComputeEngineAPIImpl engine =
                new MultiThreadedUserComputeEngineAPIImpl();

        JobConfig config = new JobConfig(
                input.toString(), output.toString(), ';');

        String status = engine.startJob(config);

        Assertions.assertEquals("Job completed", status);

        String result = Files.readString(output);

        Assertions.assertEquals(3, result.split(";").length);
    }
}
