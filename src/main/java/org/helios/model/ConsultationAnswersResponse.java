package org.helios.model;

import lombok.Builder;
import lombok.Value;

import java.util.Collection;

@Value
@Builder
public class ConsultationAnswersResponse {

    boolean medicationRejected;
    Collection<String> issues;
    Collection<String> reasonsForRejection;
}
