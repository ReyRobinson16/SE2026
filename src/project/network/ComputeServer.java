
package project.network;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import project.api.ComputationAPIImpl;
import project.api.JobConfig;
import project.api.MultiThreadedUserComputeEngineAPIImpl;
import project.api.UserComputeEngineAPI;

import project.grpc.ComputeServiceGrpc;
import project.grpc.JobRequest;
import project.grpc.JobResponse;

public class ComputeServer
        extends ComputeServiceGrpc.ComputeServiceImplBase {

    private static final int PORT = 50051;
    private static final int STORAGE_PORT = 50052;

    private final StorageClient storage =
            new StorageClient("localhost", STORAGE_PORT);

    private final UserComputeEngineAPI engine =
            new MultiThreadedUserComputeEngineAPIImpl(
                    new ComputationAPIImpl(), storage);

    @Override
    public synchronized void startJob(
            JobRequest request,
            StreamObserver<JobResponse> observer) {

        String status;

        try {
            status = processJob(request);

        } catch (IOException | RuntimeException e) {
            status = "ERROR: " + e.getMessage();
        }

        JobResponse response = JobResponse.newBuilder()
                .setSuccess("Job completed".equals(status))
                .setMessage(status)
                .build();

        observer.onNext(response);
        observer.onCompleted();
    }

    private String processJob(JobRequest request)
            throws IOException {

        if (!request.hasInputFile()
                && !request.hasNumbers()) {
            return "ERROR: No input provided";
        }

        if (request.getOutputFile().isBlank()) {
            return "ERROR: No output file provided";
        }

        Path input = Files.createTempFile("input", ".data");

        try {
            if (request.hasInputFile()) {
                Files.write(input,
                        request.getInputFile().toByteArray());
            } else {
                Files.writeString(input, request.getNumbers());
            }

            char delimiter = ',';

            if (!request.getDelimiter().isEmpty()) {
                delimiter = request.getDelimiter().charAt(0);
            }

            JobConfig config = new JobConfig(
                    input.toAbsolutePath().toString(),
                    request.getOutputFile(),
                    delimiter);

            return engine.startJob(config);

        } finally {
            Files.deleteIfExists(input);
        }
    }

    public static void main(String[] args)
            throws IOException, InterruptedException {

        Server server = ServerBuilder.forPort(PORT)
                .addService(new ComputeServer())
                .build()
                .start();

        System.out.println(
                "Compute server started on port " + PORT);

        server.awaitTermination();
    }
}
