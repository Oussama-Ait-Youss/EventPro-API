package com.eventpro.api.aop;

import com.eventpro.api.aop.annotation.Auditable;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;
import org.springframework.data.repository.Repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class AopTest {
    @Test
    void shouldExecuteAuditedMethodAndReturnValue() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("EventService.create()");
        when(joinPoint.proceed()).thenReturn("created");
        Auditable auditable = mock(Auditable.class);
        when(auditable.action()).thenReturn("CREATE");
        when(auditable.resource()).thenReturn("EVENT");

        Object result = new AuditAspect().auditOperation(joinPoint, auditable);

        assertThat(result).isEqualTo("created");
        verify(joinPoint).proceed();
    }

    @Test
    void shouldPropagateAuditedFailure() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("EventService.create()");
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("failed"));
        Auditable auditable = mock(Auditable.class);
        when(auditable.action()).thenReturn("CREATE");
        when(auditable.resource()).thenReturn("EVENT");

        assertThatThrownBy(() -> new AuditAspect().auditOperation(joinPoint, auditable))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("failed");
    }

    @Test
    void shouldMeasureSuccessfulAndFailedServiceCalls() throws Throwable {
        PerformanceAspect aspect = new PerformanceAspect();
        ProceedingJoinPoint serviceJoinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(serviceJoinPoint.getSignature()).thenReturn(signature);
        when(signature.toShortString()).thenReturn("EventService.create()");
        when(serviceJoinPoint.getTarget()).thenReturn(new Object());
        when(serviceJoinPoint.proceed()).thenReturn(42);
        aspect.serviceMethods();

        assertThat(aspect.measureExecutionTime(serviceJoinPoint)).isEqualTo(42);

        when(serviceJoinPoint.proceed()).thenThrow(new IllegalArgumentException("bad"));
        assertThatThrownBy(() -> aspect.measureExecutionTime(serviceJoinPoint))
                .isInstanceOf(IllegalArgumentException.class);

        ProceedingJoinPoint repositoryJoinPoint = mock(ProceedingJoinPoint.class);
        when(repositoryJoinPoint.getSignature()).thenReturn(signature);
        when(repositoryJoinPoint.getTarget()).thenReturn(mock(Repository.class));
        when(repositoryJoinPoint.proceed()).thenReturn("stored");
        assertThat(aspect.measureExecutionTime(repositoryJoinPoint)).isEqualTo("stored");
        aspect.repositoryMethods();
    }
}
