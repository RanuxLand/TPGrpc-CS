package stub;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

public class MessageClient {

    public static void main(String[] args) {

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        SalutationGrpc.SalutationStub asyncStub = SalutationGrpc.newStub(channel);

        // observer pour recevoir la réponse finale du serveur
        StreamObserver<SalutationOuterClass.SalutResponse> responseObserver =
                new StreamObserver<>() {

                    @Override
                    public void onNext(SalutationOuterClass.SalutResponse response) {
                        System.out.println("Réponse du serveur : " + response.getMessage());
                    }

                    @Override
                    public void onError(Throwable t) {
                        System.err.println("Erreur : " + t.getMessage());
                    }

                    @Override
                    public void onCompleted() {
                        System.out.println("Fin de la communication.");
                    }
                };

        // observer pour envoyer les messages au serveur
        StreamObserver<SalutationOuterClass.SalutRequest> requestObserver =
                asyncStub.message(responseObserver);

        try {
            requestObserver.onNext(SalutationOuterClass.SalutRequest.newBuilder()
                    .setName("Rania")
                    .build());

            requestObserver.onNext(SalutationOuterClass.SalutRequest.newBuilder()
                    .setName("Imane")
                    .build());

            requestObserver.onNext(SalutationOuterClass.SalutRequest.newBuilder()
                    .setName("Salma")
                    .build());

            requestObserver.onCompleted();

        } catch (Exception e) {
            requestObserver.onError(e);
        }

        // attendre que la réponse arrive
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        channel.shutdown();
    }
}
