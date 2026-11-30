
package project.network;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import com.google.protobuf.ByteString;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import project.grpc.ComputeServiceGrpc;
import project.grpc.JobRequest;
import project.grpc.JobResponse;

public class UserClient {

    private static final int PORT = 50051;

    public static void main(String[] args) {

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", PORT)
                .usePlaintext()
                .build();

        try (Scanner scanner = new Scanner(System.in)) {

            JobRequest request = createRequest(scanner);

            ComputeServiceGrpc.ComputeServiceBlockingStub stub =
                    ComputeServiceGrpc.newBlockingStub(channel);

            JobResponse response = stub.startJob(request);

            if (response.getSuccess()) {
                System.out.println("Success: "
                        + response.getMessage());
            } else {
                System.out.println("Failure: "
                        + response.getMessage());
            }

        } catch (IOException | RuntimeException e) {
            System.out.println("Failure: " + e.getMessage());

        } finally {
            channel.shutdown();
        }
    }

    private static JobRequest createRequest(Scanner scanner)
            throws IOException {

        JobRequest.Builder request = JobRequest.newBuilder();

        System.out.println("1. Upload input file");
        System.out.println("2. Enter numbers");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();

        if ("1".equals(choice)) {
            System.out.print("Enter input file path: ");

            Path path = Path.of(scanner.nextLine());

            request.setInputFile(
                    ByteString.copyFrom(Files.readAllBytes(path)));

        } else if ("2".equals(choice)) {
            System.out.print("Enter numbers: ");
            request.setNumbers(scanner.nextLine());

        } else {
            throw new IllegalArgumentException("Invalid option");
        }

        System.out.print("Enter output file path: ");
        request.setOutputFile(scanner.nextLine());

        System.out.print("Enter delimiter (Enter for default): ");
        String delimiter = scanner.nextLine();

        if (delimiter.length() > 1) {
            throw new IllegalArgumentException("Invalid delimiter");
        }

        request.setDelimiter(delimiter);

        return request.build();
    }
}
