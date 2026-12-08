package co.istad.lyhout.ecommerce.payment.domain.usecase;

import co.istad.lyhout.ecommerce.payment.domain.PaymentDomainService;
import co.istad.lyhout.ecommerce.payment.domain.dto.CreatePaymentCommand;
import co.istad.lyhout.ecommerce.payment.domain.entity.CreditEntry;
import co.istad.lyhout.ecommerce.payment.domain.entity.CreditHistory;
import co.istad.lyhout.ecommerce.payment.domain.entity.Payment;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentCancelledEvent;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentCompletedEvent;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentEvent;
import co.istad.lyhout.ecommerce.payment.domain.event.PaymentFailedEvent;
import co.istad.lyhout.ecommerce.payment.domain.exception.PaymentDomainException;
import co.istad.lyhout.ecommerce.payment.domain.mapper.PaymentDomainMapper;
import co.istad.lyhout.ecommerce.payment.domain.ports.input.message.PaymentRequestMessageListener;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.message.PaymentCancelledMessagePublisher;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.message.PaymentCompletedMessagePublisher;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.message.PaymentFailedMessagePublisher;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.repository.CreditEntryRepository;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.repository.CreditHistoryRepository;
import co.istad.lyhout.ecommerce.payment.domain.ports.output.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class PaymentUseCase implements PaymentRequestMessageListener {

    private final PaymentDomainService paymentDomainService;
    private final PaymentDomainMapper paymentDomainMapper;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentCompletedMessagePublisher paymentCompletedMessagePublisher;
    private final PaymentCancelledMessagePublisher paymentCancelledMessagePublisher;
    private final PaymentFailedMessagePublisher paymentFailedMessagePublisher;

    @Override
    public void completePayment(CreatePaymentCommand createPaymentCommand) {
        log.info("Start completePayment use case with orderId: {}", createPaymentCommand.orderId());

        Payment payment = paymentDomainMapper.createPaymentCommandToPayment(createPaymentCommand);

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        creditHistories.forEach(creditHistory -> log.info("Credit {} history: {}",
                creditHistory.getTransactionType(),
                creditHistory.getAmount().getAmount()));

        List<String> failureMessages = new ArrayList<>();
        PaymentEvent paymentEvent = paymentDomainService.validateAndInitiatePayment(payment, creditEntry,
                creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        publishPaymentEvent(paymentEvent);
    }


    @Override
    public void cancelPayment(CreatePaymentCommand cancelPaymentCommand) {
        log.info("Start cancelPayment use case with orderId: {}", cancelPaymentCommand.orderId());

        Payment payment = paymentRepository.findByOrderId(cancelPaymentCommand.orderId())
                .orElseThrow(() -> new PaymentDomainException("Payment not found for orderId: " + cancelPaymentCommand.orderId()));

        CreditEntry creditEntry = creditEntryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit entry not found for customer"));

        List<CreditHistory> creditHistories = creditHistoryRepository.findByCustomerId(payment.getCustomerId())
                .orElseThrow(() -> new PaymentDomainException("Credit history not found for customer"));

        List<String> failureMessages = new ArrayList<>();

        PaymentEvent paymentEvent = paymentDomainService.validateAndCancelPayment(payment, creditEntry, creditHistories, failureMessages);
        log.info("Payment event: {}", paymentEvent);

        // start saving into database
        paymentRepository.save(payment);
        if (failureMessages.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }

        // start publishing event into message broker
        publishPaymentEvent(paymentEvent);
    }

    // The domain service returns Completed/Cancelled on success or Failed otherwise,
    // so route each event to its own publisher instead of casting blindly
    private void publishPaymentEvent(PaymentEvent paymentEvent) {
        switch (paymentEvent) {
            case PaymentCompletedEvent completedEvent -> paymentCompletedMessagePublisher.publish(completedEvent);
            case PaymentCancelledEvent cancelledEvent -> paymentCancelledMessagePublisher.publish(cancelledEvent);
            case PaymentFailedEvent failedEvent -> paymentFailedMessagePublisher.publish(failedEvent);
            default -> throw new PaymentDomainException("Unsupported payment event: " + paymentEvent.getClass().getSimpleName());
        }
    }

}
