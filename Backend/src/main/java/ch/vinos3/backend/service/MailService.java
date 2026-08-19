package ch.vinos3.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String mailFrom;




    public void sendCancellationConfirmationMail(
            String email,
            String firstName,
            String lastName
    ) {

        String html = """
        <!DOCTYPE html>
        <html lang="de">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Bestellung storniert</title>
        </head>

        <body style="
            margin:0;
            padding:0;
            background-color:#f4f7f4;
            font-family:Arial, Helvetica, sans-serif;
            color:#1f2d24;
        ">

            <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                   style="background-color:#f4f7f4; padding:40px 16px;">
                <tr>
                    <td align="center">

                        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                               style="
                                   max-width:600px;
                                   background-color:#ffffff;
                                   border-radius:14px;
                                   overflow:hidden;
                                   border:1px solid #dfe8e1;
                               ">

                            <tr>
                                <td style="
                                    background-color:#1f5c3a;
                                    padding:28px 32px;
                                    text-align:center;
                                ">

                                    <h1 style="
                                        margin:0;
                                        color:#ffffff;
                                        font-size:28px;
                                        font-weight:700;
                                        letter-spacing:0.5px;
                                    ">
                                        vinos3
                                    </h1>

                                    <p style="
                                        margin:6px 0 0;
                                        color:#dcebe1;
                                        font-size:14px;
                                    ">
                                        Ihr Online-Shop für ausgewählte Weine
                                    </p>

                                </td>
                            </tr>

                            <tr>
                                <td style="padding:36px 32px;">

                                    <h2 style="
                                        margin:0 0 20px;
                                        color:#173f2a;
                                        font-size:22px;
                                        font-weight:700;
                                    ">
                                        Bestellung erfolgreich storniert
                                    </h2>

                                    <p style="
                                        margin:0 0 16px;
                                        font-size:15px;
                                        line-height:1.6;
                                    ">
                                        Hallo %s,
                                    </p>

                                    <p style="
                                        margin:0 0 18px;
                                        font-size:15px;
                                        line-height:1.6;
                                        color:#46554b;
                                    ">
                                        Ihre Bestellung wurde erfolgreich storniert.
                                    </p>

                                    <div style="
                                        background-color:#eef6f0;
                                        border:1px solid #cfe2d4;
                                        border-radius:10px;
                                        padding:20px 22px;
                                        margin:28px 0;
                                    ">

                                        <p style="
                                            margin:0;
                                            font-size:14px;
                                            line-height:1.7;
                                            color:#355b44;
                                        ">
                                            Der bereits bezahlte Betrag wird über die ursprünglich verwendete Zahlungsmethode zurückerstattet.
                                            Die Rückerstattung erfolgt in der Regel innerhalb der nächsten Werktage.
                                        </p>

                                    </div>

                                    <p style="
                                        margin:0 0 18px;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#46554b;
                                    ">
                                        Je nach Zahlungsanbieter oder Bank kann es etwas dauern,
                                        bis der Betrag auf Ihrem Konto sichtbar ist.
                                    </p>

                                    <p style="
                                        margin:0;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#46554b;
                                    ">
                                        Vielen Dank für Ihren Einkauf bei vinos3.
                                    </p>

                                </td>
                            </tr>

                            <tr>
                                <td style="
                                    background-color:#f7faf8;
                                    padding:22px 32px;
                                    text-align:center;
                                    border-top:1px solid #e5ece7;
                                ">

                                    <p style="
                                        margin:0 0 6px;
                                        font-size:13px;
                                        font-weight:600;
                                        color:#355b44;
                                    ">
                                        vinos3
                                    </p>

                                    <p style="
                                        margin:0;
                                        font-size:12px;
                                        color:#8a948d;
                                        line-height:1.5;
                                    ">
                                        Diese E-Mail wurde automatisch versendet.
                                        Bitte antworten Sie nicht direkt auf diese Nachricht.
                                    </p>

                                </td>
                            </tr>

                        </table>

                    </td>
                </tr>
            </table>

        </body>
        </html>
        """.formatted(
                firstName + " " + lastName
        );

        sendMail(
                email,
                "Bestellung erfolgreich storniert",
                html
        );
    }


    public void sendCancellationCodeMail(String email, String firstName, String lastName, String code) {

        String codeBoxes = code.chars()
                .mapToObj(c -> """
                <td align="center" style="padding:0 5px;">
                    <div style="
                        width:48px;
                        height:56px;
                        line-height:56px;
                        background-color:#eef6f0;
                        border:1px solid #cfe2d4;
                        border-radius:8px;
                        font-size:26px;
                        font-weight:700;
                        color:#1f5c3a;
                        text-align:center;
                    ">
                        %s
                    </div>
                </td>
                """.formatted((char) c))
                .reduce("", String::concat);


        String html = """
        <!DOCTYPE html>
        <html lang="de">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Bestellung stornieren</title>
        </head>

        <body style="
            margin:0;
            padding:0;
            background-color:#f4f7f4;
            font-family:Arial, Helvetica, sans-serif;
            color:#1f2d24;
        ">

            <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                   style="background-color:#f4f7f4; padding:40px 16px;">
                <tr>
                    <td align="center">

                        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                               style="
                                   max-width:600px;
                                   background-color:#ffffff;
                                   border-radius:14px;
                                   overflow:hidden;
                                   border:1px solid #dfe8e1;
                               ">

                            <tr>
                                <td style="
                                    background-color:#1f5c3a;
                                    padding:28px 32px;
                                    text-align:center;
                                ">

                                    <h1 style="
                                        margin:0;
                                        color:#ffffff;
                                        font-size:28px;
                                        font-weight:700;
                                        letter-spacing:0.5px;
                                    ">
                                        vinos3
                                    </h1>

                                    <p style="
                                        margin:6px 0 0;
                                        color:#dcebe1;
                                        font-size:14px;
                                    ">
                                        Ihr Online-Shop für ausgewählte Weine
                                    </p>

                                </td>
                            </tr>

                            <tr>
                                <td style="padding:36px 32px;">

                                    <h2 style="
                                        margin:0 0 20px;
                                        color:#173f2a;
                                        font-size:22px;
                                        font-weight:700;
                                    ">
                                        Bestellung stornieren
                                    </h2>

                                    <p style="
                                        margin:0 0 16px;
                                        font-size:15px;
                                        line-height:1.6;
                                    ">
                                        Hallo %s,
                                    </p>

                                    <p style="
                                        margin:0 0 18px;
                                        font-size:15px;
                                        line-height:1.6;
                                        color:#46554b;
                                    ">
                                        wir haben eine Anfrage zur Stornierung Ihrer Bestellung erhalten.
                                        Geben Sie den folgenden Bestätigungscode ein, um die Stornierung abzuschließen.
                                    </p>

                                    <table cellpadding="0"
                                           cellspacing="0"
                                           border="0"
                                           align="center"
                                           style="
                                               margin:32px auto;
                                               border-collapse:separate;
                                           ">
                                        <tr>
                                            %s
                                        </tr>
                                    </table>

                                    <p style="
                                        margin:0 0 12px;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#46554b;
                                        text-align:center;
                                    ">
                                        Der Code ist
                                        <strong style="color:#1f5c3a;">
                                            10 Minuten gültig
                                        </strong>.
                                    </p>

                                    <p style="
                                        margin:0 0 28px;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#46554b;
                                    ">
                                        Falls Sie diese Stornierung nicht angefordert haben,
                                        können Sie diese E-Mail einfach ignorieren.
                                        Ihre Bestellung bleibt unverändert bestehen.
                                    </p>

                                    <div style="
                                        background-color:#f7faf8;
                                        border:1px solid #e0e9e2;
                                        border-radius:8px;
                                        padding:16px 18px;
                                    ">

                                        <p style="
                                            margin:0;
                                            font-size:13px;
                                            line-height:1.6;
                                            color:#667169;
                                        ">
                                            <strong style="color:#355b44;">
                                                Sicherheitshinweis:
                                            </strong>
                                            Geben Sie diesen Code niemals an andere Personen weiter.
                                            Mitarbeitende von vinos3 werden Sie niemals nach diesem Code fragen.
                                        </p>

                                    </div>

                                </td>
                            </tr>

                            <tr>
                                <td style="
                                    background-color:#f7faf8;
                                    padding:22px 32px;
                                    text-align:center;
                                    border-top:1px solid #e5ece7;
                                ">

                                    <p style="
                                        margin:0 0 6px;
                                        font-size:13px;
                                        font-weight:600;
                                        color:#355b44;
                                    ">
                                        vinos3
                                    </p>

                                    <p style="
                                        margin:0;
                                        font-size:12px;
                                        color:#8a948d;
                                        line-height:1.5;
                                    ">
                                        Diese E-Mail wurde automatisch versendet.
                                        Bitte antworten Sie nicht direkt auf diese Nachricht.
                                    </p>

                                </td>
                            </tr>

                        </table>

                    </td>
                </tr>
            </table>

        </body>
        </html>
        """.formatted(
                firstName + " " + lastName,
                codeBoxes
        );

        sendMail(email, "Confirm your order cancellation", html);
    }

    public void sendMail(String to, String subject, String htmlBody) {

        MimeMessage message = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setFrom(mailFrom);


            helper.setText(htmlBody, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new IllegalStateException("Could not send mail!", e);
        }
    }

}
