package presentation

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import application.CheckAccessUseCase
import application.port.PasswordVerifier
import application.port.ResourceRepository
import application.port.UserRepository
import presentation.cli.CliApplication
import presentation.cli.CliArgumentsParser
import presentation.cli.HelpPrinter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CliApplicationTest {
    @Test
    fun `prints help and returns code one before looking up users`() {
        val checkAccess = CheckAccessUseCase(
            UserRepository { error("Help must not query users") },
            ResourceRepository { error("Help must not query resources") },
            PasswordVerifier { _, _ -> error("Help must not verify credentials") }
        )
        val output = ByteArrayOutputStream()

        PrintStream(output, true, Charsets.UTF_8.name()).use { stream ->
            val cli = CliApplication(CliArgumentsParser(), HelpPrinter(stream), checkAccess)

            assertEquals(1, cli.execute(arrayOf("--help")))
        }
        assertTrue(output.toString(Charsets.UTF_8.name()).contains("--volume"))
    }
}
