
package project.network;

import java.io.IOException;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;

import project.api.ComputeResult;
import project.api.DataStorageAPI;
import project.api.DataStorageAPIImpl;
import project.api.InputData;
import project.api.StorageConfig;

import project.grpc.InputResponse;
import project.grpc.StorageRequest;
import project.grpc.StorageResponse;
import project.grpc.StorageServiceGrpc;
import project.grpc.WriteRequest;

public class StorageServer
        extends StorageServiceGrpc.StorageServiceImplBase {

    private static final int PORT = 50052;

    private final DataStorageAPI storage =
            new DataStorageAPIImpl();

    @Override
    public void readInputData(
            StorageRequest request,
            StreamObserver<InputResponse> observer) {

        InputData data = storage.readInputData(
                createConfig(request));

        InputResponse.Builder response =
                InputResponse.newBuilder();

        if (data != null) {
            response.addAllNumbers(data.getNumbers());
            response.setSuccess(true);
        } else {
            response.setSuccess(false);
        }

        observer.onNext(response.build());
        observer.onCompleted();
    }

    @Override
    public void writeData(
            WriteRequest request,
            StreamObserver<StorageResponse> observer) {

        StorageConfig config =
                createConfig(request.getConfig());

        ComputeResult result =
                new ComputeResult(request.getOutput());

        String status = storage.writeData(config, result);

        sendResponse(status, observer);
    }

    @Override
    public void clearOutput(
            StorageRequest request,
            StreamObserver<StorageResponse> observer) {

        String status = storage.clearOutput(
                createConfig(request));

        sendResponse(status, observer);
    }

    private StorageConfig createConfig(
            StorageRequest request) {

        char delimiter = ',';

        if (!request.getDelimiter().isEmpty()) {
            delimiter = request.getDelimiter().charAt(0);
        }

        return new StorageConfig(
                request.getInputSource(),
                request.getOutputDestination(),
                delimiter);
    }

    private void sendResponse(
            String status,
            StreamObserver<StorageResponse> observer) {

        StorageResponse response =
                StorageResponse.newBuilder()
                        .setStatus(status)
                        .build();

        observer.onNext(response);
        observer.onCompleted();
    }

    public static void main(String[] args)
            throws IOException, InterruptedException {

        Server server = ServerBuilder.forPort(PORT)
                .addService(new StorageServer())
                .build()
                .start();

        System.out.println(
                "Storage server started on port " + PORT);

        server.awaitTermination();
    }
}
