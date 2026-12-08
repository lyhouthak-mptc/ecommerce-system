package co.istad.lyhout.ecommerce.order.messaging.mapper;

import co.istad.lyhout.ecommerce.order.domain.dto.CancelOrderPaymentCommand;
import co.istad.lyhout.ecommerce.order.domain.dto.CompleteOrderPaymentCommand;
import co.istad.haklyhout.ecommerce.rocketmq.model.PaymentResponseModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMessagingMapper {

    CompleteOrderPaymentCommand paymentResponseModelToCompleteOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel
    );

    CancelOrderPaymentCommand paymentResponseModelToCancelOrderPaymentCommand(
            PaymentResponseModel paymentResponseModel
    );
}
