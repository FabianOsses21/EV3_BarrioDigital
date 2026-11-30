package cl.barriodigital.notify;
import cl.barriodigital.common.CommandEvent;
import cl.barriodigital.common.MessagingNames;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class NotificationProcessor {
  private final ReceiptRepository repo; private final boolean failEnabled;
  private final ObjectProvider<JavaMailSender> mailSender;
  private final String mailFrom;
  public NotificationProcessor(ReceiptRepository repo,ObjectProvider<JavaMailSender> mailSender,@Value("${app.mail.from:avisos@barriodigital.test}") String mailFrom,@Value("${app.consumer.demo-failure-enabled:false}")boolean failEnabled){this.repo=repo;this.failEnabled=failEnabled;this.mailSender=mailSender;this.mailFrom=mailFrom;}
  @Transactional public boolean process(CommandEvent event,String queue) {
    if(event.eventId()==null||event.requestId()==null||event.correlationId()==null||event.eventType()==null)
      throw new IllegalArgumentException("Evento incompleto");
    String key=event.eventId()+"|"+queue;
    if(repo.existsById(key))return false;
    if(MessagingNames.Q_EMAIL.equals(queue)&&failEnabled&&"error@barriodigital.test".equalsIgnoreCase(event.email()))
      throw new IllegalStateException("Error controlado de notificación EP2");
    var receipt = new Receipt(event,queue);
    if (MessagingNames.Q_EMAIL.equals(queue)) {
      var sender = mailSender.getIfAvailable();
      if (sender != null) {
        var message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(event.email());
        message.setSubject("Barrio Digital: " + event.asunto());
        message.setText("Trámite " + event.requestId() + " en estado " + event.estado() + ".");
        sender.send(message);
        receipt.result = "EMAIL_ACEPTADO_SMTP";
      }
    }
    repo.saveAndFlush(receipt);
    return true;
  }
}
