package com.example.demo.local;

import com.example.demo.endpoint.event.EventProducer;
import com.example.demo.endpoint.event.consumer.EventServiceInvoker;
import com.example.demo.endpoint.event.consumer.model.TypedEvent;
import com.example.demo.endpoint.event.model.PojaEvent;
import com.example.demo.file.zip.FileTyper;
import com.example.demo.mail.Email;
import com.example.demo.mail.EmailConf;
import com.example.demo.mail.Mailer;
import java.util.Collection;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Local-only stubs: no AWS call. Enabled by adding poja.local.stub=true in the local .env file.
 * Never enabled on Poja because the deployed environment does not have that property.
 */
@Configuration
@ConditionalOnProperty(name = "poja.local.stub", havingValue = "true")
@Slf4j
public class LocalStubConf {

  @Bean
  @Primary
  @SuppressWarnings({"rawtypes", "unchecked"})
  public EventProducer localEventProducer(EventServiceInvoker eventServiceInvoker) {
    return new EventProducer(null, null, "local", null) {
      @Override
      public void accept(Collection events) {
        for (Object event : events) {
          log.info("[LOCAL] Event published: {}", event);
          eventServiceInvoker.accept(
              new TypedEvent(event.getClass().getTypeName(), (PojaEvent) event));
        }
      }
    };
  }

  @Bean
  @Primary
  public Mailer localMailer(EmailConf emailConf, FileTyper fileTyper) {
    return new Mailer(emailConf, fileTyper) {
      @Override
      public void accept(Email email) {
        log.info(
            "[LOCAL] Email to={} cc={} bcc={} subject={} body={}",
            email.to(),
            email.cc(),
            email.bcc(),
            email.subject(),
            email.htmlBody());
      }
    };
  }
}
