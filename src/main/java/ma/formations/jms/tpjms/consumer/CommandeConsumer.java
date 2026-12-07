package ma.formations.jms.tpjms.consumer;

import ma.formations.jms.tpjms.model.Commande;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {
    private static final Logger log =
            LoggerFactory.getLogger(CommandeConsumer.class);

    /**
     * Écoute la QUEUE. Si on lance 2 instances de l'application,
     * chaque commande n'est traitée que par UNE seule des deux.
     */
    @JmsListener(destination = "${app.queue.commandes}")
    public void recevoirCommande(Commande commande) {
        log.info("⬅  Commande reçue : {}", commande);

        // Simulation d'une erreur métier pour démontrer la relivraison
        if (commande.getMontant().signum() < 0) {
            throw new IllegalArgumentException("Montant négatif interdit : " + commande.getId());
        }

        log.info("✅ Commande {} traitée pour {}",
                commande.getId(), commande.getClient());
    }

    /**
     * Écoute le TOPIC avec la factory dédiée.
     * Ces deux abonnés reçoivent CHACUN une copie de chaque
     notification.
     */
    @JmsListener(destination = "${app.topic.notifications}",
            containerFactory = "topicListenerFactory")
    public void abonneEmail(String message) {
        log.info("📧 [Abonné Email] a reçu : {}", message);
    }
    @JmsListener(destination = "${app.topic.notifications}",
            containerFactory = "topicListenerFactory")
    public void abonneSms(String message) {
        log.info("📱 [Abonné SMS] a reçu : {}", message);
    }
}