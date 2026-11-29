
package project.network;

import java.util.ArrayList;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import project.api.ComputeResult;
import project.api.DataStorageAPI;
import project.api.InputData;
import project.api.StorageConfig;

import project.grpc.InputResponse;
import project.grpc.StorageRequest;
import project.grpc.StorageServiceGrpc;
import project.grpc.WriteRequest;

public class StorageClient implements DataStorageAPI {

    private final ManagedChannel channel;

    private final StorageServiceGrpc.StorageServiceBlockingStub stub;

    public StorageClient(String host, int port) {

        channel = ManagedChannelBuilder
                .forAddress(host, port)
                .usePlaintext()
                .build();

        stub = StorageServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public InputData readInputData(StorageConfig config) {

        InputResponse response =
                stub.readInputData(createRequest(config));

        if (!response.getSuccess()) {
            return null;
        }

        return new InputData(
                new ArrayList<>(response.getNumbersList()));
    }

    @Override
    public String writeData(
            StorageConfig config,
            ComputeResult result) {

        WriteRequest request = WriteRequest.newBuilder()
                .setConfig(createRequest(config))
                .setOutput(result.getOutput())
                .build();

        return stub.writeData(request).getStatus();
    }

    @Override
    public String clearOutput(StorageConfig config) {

        return stub.clearOutput(
                createRequest(config)).getStatus();
    }

    private StorageRequest createRequest(
            StorageConfig config) {

        return StorageRequest.newBuilder()
                .setInputSource(config.getInputSource())
                .setOutputDestination(
                        config.getOutputDestination())
                .setDelimiter(
                        String.valueOf(config.getDelimiter()))
                .build();
    }

    public void shutdown() {
        channel.shutdown();
    }
}
