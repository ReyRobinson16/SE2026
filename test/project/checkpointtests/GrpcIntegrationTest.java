
package project.checkpointtests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import project.api.ComputeResult;
import project.api.InputData;
import project.api.StorageConfig;

import project.network.StorageClient;
import project.network.StorageServer;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GrpcIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    public void testStorageCommunication() throws IOException {

        Server server = ServerBuilder.forPort(0)
                .addService(new StorageServer())
                .build()
                .start();

        StorageClient client =
                new StorageClient("localhost", server.getPort());

        try {
            Path input = tempDir.resolve("input.data");
            Path output = tempDir.resolve("output.data");

            Files.writeString(input, "5,10,15");

            StorageConfig config = new StorageConfig(
                    input.toString(),
                    output.toString(),
                    ';');

            InputData data = client.readInputData(config);

            assertEquals(List.of(5, 10, 15), data.getNumbers());

            assertEquals("SUCCESS", client.clearOutput(config));

            assertEquals("SUCCESS", client.writeData(
                    config, new ComputeResult("3")));

            assertEquals("SUCCESS", client.writeData(
                    config, new ComputeResult("7")));

            assertEquals("3;7", Files.readString(output));

        } finally {
            client.shutdown();
            server.shutdownNow();
        }
    }
}
