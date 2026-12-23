package com.atole.wallet.data.bank

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BanksTest {
    private val nu = banks.first { it.name == "Nu" }

    @Test fun nuDeposit() = assertEquals(BankMovement(70_000, null), nu.parse("Recibiste \$700.00 en tu Cuenta Nu."))

    @Test fun nuPurchaseWithThousands() = assertEquals(
        BankMovement(-125_050, "SUPERMERCADO LA ESQUINA"),
        nu.parse("Compraste en SUPERMERCADO LA ESQUINA con tu tarjeta de Cuenta Nu por \$1,250.50 el 01/09/2026 10:15."),
    )

    @Test fun ignoresOtherTexts() {
        assertNull(nu.parse("Recibiste \$500.00 de JUAN PEREZ."))
        assertNull(nu.parse("Tu estado de cuenta está listo"))
    }
}
