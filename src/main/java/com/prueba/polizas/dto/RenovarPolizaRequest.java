package com.prueba.polizas.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

public class RenovarPolizaRequest {

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal ipc;

    public BigDecimal getIpc() {
        return ipc;
    }

    public void setIpc(BigDecimal ipc) {
        this.ipc = ipc;
    }
}
