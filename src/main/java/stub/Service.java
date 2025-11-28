package stub;

import io.grpc.stub.StreamObserver;

public class Service extends SalutationGrpc.SalutationImplBase {

    @Override
    public StreamObserver<SalutationOuterClass.SalutRequest> message(
            StreamObserver<SalutationOuterClass.SalutResponse> responseObserver) {

        return new StreamObserver<SalutationOuterClass.SalutRequest>() {

            StringBuilder names = new StringBuilder();

            @Override
            public void onNext(SalutationOuterClass.SalutRequest request) {
                // Chaque message du client → on ajoute le nom
                names.append(request.getName()).append(", ");
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Erreur reçue : " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                // Quand le client a fini d'envoyer → on renvoie une seule réponse
                String responseMessage = "Salut à tous : " + names;
                SalutationOuterClass.SalutResponse response =
                        SalutationOuterClass.SalutResponse.newBuilder()
                                .setMessage(responseMessage)
                                .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }
        };
    }
}
