package ch.vinos3.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;


@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.from}")
    private String mailFrom;


    public void send2faEnableCodeMail(
            String email,
            String firstName,
            String lastName,
            String code
    ) {

        String codeBoxes = code.chars()
                .mapToObj(c -> """
        <td align="center" style="padding:0 5px;">
            <div style="
                width:48px;
                height:56px;
                line-height:56px;
                background-color:#fdf1e4;
                border:1px solid #ead8c2;
                border-radius:8px;
                font-size:26px;
                font-weight:700;
                color:#2f4b3c;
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
    <title>Zwei-Faktor-Authentifizierung aktivieren</title>
</head>

<body style="
    margin:0;
    padding:0;
    background-color:#fefaf5;
    font-family:Arial, Helvetica, sans-serif;
    color:#1a1a1a;
">

    <table width="100%%" cellpadding="0" cellspacing="0" border="0"
           style="background-color:#fefaf5; padding:40px 16px;">
        <tr>
            <td align="center">

                <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                       style="
                           max-width:600px;
                           background-color:#ffffff;
                           border-radius:16px;
                           overflow:hidden;
                           border:1px solid #d7e2d9;
                           box-shadow:0 10px 32px rgba(47, 75, 60, 0.10);
                       ">

                    <tr>
                        <td style="
                            background-color:#f3f7f3;
                            background-image:linear-gradient(180deg, #eaf1ec 0%%, #f7f1e8 58%%, #fefaf5 100%%);
                            padding:40px 32px 34px;
                            text-align:center;
                            border-top:6px solid #2f4b3c;
                            border-bottom:1px solid #d7e2d9;
                        ">

                            <img src="https://static.3vinos.ch/logo_no_background.png"
                                 alt="3Vinos Logo"
                                 width="118"
                                 style="display:block; width:118px; max-width:118px; height:auto; margin:0 auto 16px auto; border:0; outline:none; text-decoration:none;">

                            <h1 style="
                                margin:0;
                                color:#203a2d;
                                font-size:32px;
                                line-height:1.15;
                                font-weight:700;
                                letter-spacing:-0.4px;
                            ">
                                3Vinos
                            </h1>

                            <div style="width:52px; height:2px; background-color:#6f8777; margin:14px auto 12px auto;"></div>

                            <p style="
                                margin:0;
                                color:#4a4a4a;
                                font-size:13px;
                            ">
                                Ihr Online-Shop für ausgewählte Weine
                            </p>

                        </td>
                    </tr>

                    <tr>
                        <td style="padding:36px 32px;">

                            <h2 style="
                                margin:0 0 20px;
                                color:#203a2d;
                                font-size:22px;
                                font-weight:700;
                                border-left:4px solid #2f4b3c;
                                padding-left:12px;
                            ">
                                Zwei-Faktor-Authentifizierung aktivieren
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
                                color:#4a4a4a;
                            ">
                                Sie haben die Aktivierung der Zwei-Faktor-Authentifizierung
                                für Ihr 3Vinos-Konto angefordert.
                                Geben Sie den folgenden Bestätigungscode ein, um die Aktivierung abzuschließen.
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
                                color:#4a4a4a;
                                text-align:center;
                            ">
                                Der Code ist
                                <strong style="color:#2f4b3c;">
                                    10 Minuten gültig
                                </strong>.
                            </p>

                            <p style="
                                margin:0 0 28px;
                                font-size:14px;
                                line-height:1.6;
                                color:#4a4a4a;
                            ">
                                Falls Sie die Aktivierung der Zwei-Faktor-Authentifizierung
                                nicht angefordert haben, können Sie diese E-Mail ignorieren.
                                An den Sicherheitseinstellungen Ihres Kontos wird nichts geändert.
                            </p>

                            <div style="
                                background-color:#f7faf7;
                                border:1px solid #dbe5dd;
                                border-left:3px solid #78907f;
                                border-radius:8px;
                                padding:16px 18px;
                            ">

                                <p style="
                                    margin:0;
                                    font-size:13px;
                                    line-height:1.6;
                                    color:#6a6a6a;
                                ">
                                    <strong style="color:#2f4b3c;">
                                        Sicherheitshinweis:
                                    </strong>
                                    Geben Sie diesen Code niemals an andere Personen weiter.
                                    Mitarbeitende von 3Vinos werden Sie niemals nach diesem Code fragen.
                                </p>

                            </div>

                        </td>
                    </tr>

                    <tr>
                        <td style="
                            background-color:#2f4b3c;
                            padding:24px 32px;
                            text-align:center;
                            border-top:1px solid #263f34;
                        ">

                            <p style="
                                margin:0 0 6px;
                                font-size:13px;
                                font-weight:700;
                                color:#ffffff;
                                letter-spacing:0.04em;
                            ">
                                3Vinos
                            </p>

                            <p style="
                                margin:0;
                                font-size:12px;
                                color:#dce6df;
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

        sendMail(
                email,
                "Zwei-Faktor-Authentifizierung aktivieren",
                html
        );
    }

    public void send2faCodeMail(String email, String firstName, String lastName, String code) {

        String codeBoxes = code.chars()
                .mapToObj(c -> """
            <td align="center" style="padding:0 5px;">
                <div style="
                    width:48px;
                    height:56px;
                    line-height:56px;
                    background-color:#fdf1e4;
                    border:1px solid #ead8c2;
                    border-radius:8px;
                    font-size:26px;
                    font-weight:700;
                    color:#2f4b3c;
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
        <title>Anmeldung bestätigen</title>
    </head>

    <body style="
        margin:0;
        padding:0;
        background-color:#fefaf5;
        font-family:Arial, Helvetica, sans-serif;
        color:#1a1a1a;
    ">

        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
               style="background-color:#fefaf5; padding:40px 16px;">
            <tr>
                <td align="center">

                    <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                           style="
                               max-width:600px;
                               background-color:#ffffff;
                               border-radius:16px;
                               overflow:hidden;
                               border:1px solid #d7e2d9;
                               box-shadow:0 10px 32px rgba(47, 75, 60, 0.10);
                           ">

                        <tr>
                            <td style="
                                background-color:#f3f7f3;
                                background-image:linear-gradient(180deg, #eaf1ec 0%%, #f7f1e8 58%%, #fefaf5 100%%);
                                padding:40px 32px 34px;
                                text-align:center;
                                border-top:6px solid #2f4b3c;
                                border-bottom:1px solid #d7e2d9;
                            ">

                                <img src="https://static.3vinos.ch/logo_no_background.png"
                                     alt="3Vinos Logo"
                                     width="118"
                                     style="display:block; width:118px; max-width:118px; height:auto; margin:0 auto 16px auto; border:0; outline:none; text-decoration:none;">


                                <h1 style="
                                    margin:0;
                                    color:#203a2d;
                                    font-size:32px;
                                    line-height:1.15;
                                    font-weight:700;
                                    letter-spacing:-0.4px;
                                ">
                                    3Vinos
                                </h1>

                                <div style="width:52px; height:2px; background-color:#6f8777; margin:14px auto 12px auto;"></div>

                                <p style="
                                    margin:0;
                                    color:#4a4a4a;
                                    font-size:13px;
                                ">
                                    Ihr Online-Shop für ausgewählte Weine
                                </p>

                            </td>
                        </tr>

                        <tr>
                            <td style="padding:36px 32px;">

                                <h2 style="
                                    margin:0 0 20px;
                                    color:#203a2d;
                                    font-size:22px;
                                    font-weight:700;
                                    border-left:4px solid #2f4b3c;
                                    padding-left:12px;
                                ">
                                    Anmeldung bestätigen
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
                                    color:#4a4a4a;
                                ">
                                    für Ihre Anmeldung wurde ein Bestätigungscode angefordert.
                                    Geben Sie den folgenden Code ein, um sich anzumelden.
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
                                    color:#4a4a4a;
                                    text-align:center;
                                ">
                                    Der Code ist
                                    <strong style="color:#2f4b3c;">
                                        10 Minuten gültig
                                    </strong>.
                                </p>

                                <p style="
                                    margin:0 0 28px;
                                    font-size:14px;
                                    line-height:1.6;
                                    color:#4a4a4a;
                                ">
                                    Falls Sie diese Anmeldung nicht angefordert haben,
                                    können Sie diese E-Mail einfach ignorieren.
                                    Ihr Konto bleibt geschützt.
                                </p>

                                <div style="
                                    background-color:#f7faf7;
                                    border:1px solid #dbe5dd;
                                    border-left:3px solid #78907f;
                                    border-radius:8px;
                                    padding:16px 18px;
                                ">

                                    <p style="
                                        margin:0;
                                        font-size:13px;
                                        line-height:1.6;
                                        color:#6a6a6a;
                                    ">
                                        <strong style="color:#2f4b3c;">
                                            Sicherheitshinweis:
                                        </strong>
                                        Geben Sie diesen Code niemals an andere Personen weiter.
                                        Mitarbeitende von 3Vinos werden Sie niemals nach diesem Code fragen.
                                    </p>

                                </div>

                            </td>
                        </tr>

                        <tr>
                            <td style="
                                background-color:#2f4b3c;
                                padding:24px 32px;
                                text-align:center;
                                border-top:1px solid #263f34;
                            ">

                                <p style="
                                    margin:0 0 6px;
                                    font-size:13px;
                                    font-weight:700;
                                    color:#ffffff;
                                    letter-spacing:0.04em;
                                ">
                                    3Vinos
                                </p>

                                <p style="
                                    margin:0;
                                    font-size:12px;
                                    color:#dce6df;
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

        sendMail(email, "Ihr Anmeldecode für 3Vinos", html);
    }

    public void sendAccountBlockedMail(String email, String firstName, String lastName) {

        String html = """
    <!DOCTYPE html>
    <html lang="de">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Konto vorübergehend gesperrt</title>
    </head>

    <body style="
        margin:0;
        padding:0;
        background-color:#fefaf5;
        font-family:Arial, Helvetica, sans-serif;
        color:#1a1a1a;
    ">

        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
               style="background-color:#fefaf5; padding:40px 16px;">
            <tr>
                <td align="center">

                    <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                           style="
                               max-width:600px;
                               background-color:#ffffff;
                               border-radius:16px;
                               overflow:hidden;
                               border:1px solid #d7e2d9;
                               box-shadow:0 10px 32px rgba(47, 75, 60, 0.10);
                           ">

                        <tr>
                            <td style="
                                background-color:#f3f7f3;
                                background-image:linear-gradient(180deg, #eaf1ec 0%%, #f7f1e8 58%%, #fefaf5 100%%);
                                padding:40px 32px 34px;
                                text-align:center;
                                border-top:6px solid #2f4b3c;
                                border-bottom:1px solid #d7e2d9;
                            ">

                                <img src="https://static.3vinos.ch/logo_no_background.png"
                                     alt="3Vinos Logo"
                                     width="118"
                                     style="display:block; width:118px; max-width:118px; height:auto; margin:0 auto 16px auto; border:0; outline:none; text-decoration:none;">


                                <h1 style="
                                    margin:0;
                                    color:#203a2d;
                                    font-size:32px;
                                    line-height:1.15;
                                    font-weight:700;
                                    letter-spacing:-0.4px;
                                ">
                                    3Vinos
                                </h1>

                                <div style="width:52px; height:2px; background-color:#6f8777; margin:14px auto 12px auto;"></div>

                                <p style="
                                    margin:0;
                                    color:#4a4a4a;
                                    font-size:13px;
                                ">
                                    Ihr Online-Shop für ausgewählte Weine
                                </p>

                            </td>
                        </tr>

                        <tr>
                            <td style="padding:36px 32px;">

                                <h2 style="
                                    margin:0 0 20px;
                                    color:#203a2d;
                                    font-size:22px;
                                    font-weight:700;
                                    border-left:4px solid #2f4b3c;
                                    padding-left:12px;
                                ">
                                    Konto vorübergehend gesperrt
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
                                    color:#4a4a4a;
                                ">
                                    aufgrund mehrerer fehlgeschlagener Anmeldeversuche wurde Ihr Konto
                                    zu Ihrer Sicherheit vorübergehend gesperrt.
                                </p>

                                <div style="
                                    background-color:#edf3ee;
                                    border:1px solid #d2dfd5;
                                    border-radius:10px;
                                    padding:20px 22px;
                                    margin:28px 0;
                                ">

                                    <p style="
                                        margin:0;
                                        font-size:14px;
                                        line-height:1.7;
                                        color:#2f4b3c;
                                    ">
                                        Die Sperre wird automatisch nach
                                        <strong>12 Stunden</strong>
                                        aufgehoben. Ein manuelles Entsperren ist nicht erforderlich.
                                    </p>

                                </div>

                                <p style="
                                    margin:0 0 18px;
                                    font-size:14px;
                                    line-height:1.6;
                                    color:#4a4a4a;
                                ">
                                    Falls Sie diese Anmeldeversuche nicht selbst durchgeführt haben,
                                    empfehlen wir Ihnen, Ihr Passwort nach Ablauf der Sperre zu ändern.
                                </p>

                                <div style="
                                    background-color:#f7faf7;
                                    border:1px solid #dbe5dd;
                                    border-left:3px solid #78907f;
                                    border-radius:8px;
                                    padding:16px 18px;
                                ">

                                    <p style="
                                        margin:0;
                                        font-size:13px;
                                        line-height:1.6;
                                        color:#6a6a6a;
                                    ">
                                        <strong style="color:#2f4b3c;">
                                            Sicherheitshinweis:
                                        </strong>
                                        Teilen Sie Ihre Zugangsdaten niemals mit anderen Personen.
                                        Mitarbeitende von 3Vinos werden Sie niemals nach Ihrem Passwort fragen.
                                    </p>

                                </div>

                            </td>
                        </tr>

                        <tr>
                            <td style="
                                background-color:#2f4b3c;
                                padding:24px 32px;
                                text-align:center;
                                border-top:1px solid #263f34;
                            ">

                                <p style="
                                    margin:0 0 6px;
                                    font-size:13px;
                                    font-weight:700;
                                    color:#ffffff;
                                    letter-spacing:0.04em;
                                ">
                                    3Vinos
                                </p>

                                <p style="
                                    margin:0;
                                    font-size:12px;
                                    color:#dce6df;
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

        sendMail(email, "Ihr Konto wurde vorübergehend gesperrt", html);
    }


    public void sendWelcomeMail(String email, String firstName, String lastName) {

        String html = """
    <!DOCTYPE html>
    <html lang="de">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Willkommen bei 3Vinos</title>
    </head>

    <body style="
        margin:0;
        padding:0;
        background-color:#fefaf5;
        font-family:Arial, Helvetica, sans-serif;
        color:#1a1a1a;
    ">

        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
               style="background-color:#fefaf5; padding:40px 16px;">
            <tr>
                <td align="center">

                    <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                           style="
                               max-width:600px;
                               background-color:#ffffff;
                               border-radius:16px;
                               overflow:hidden;
                               border:1px solid #d7e2d9;
                               box-shadow:0 10px 32px rgba(47, 75, 60, 0.10);
                           ">

                        <tr>
                            <td style="
                                background-color:#f3f7f3;
                                background-image:linear-gradient(180deg, #eaf1ec 0%%, #f7f1e8 58%%, #fefaf5 100%%);
                                padding:40px 32px 34px;
                                text-align:center;
                                border-top:6px solid #2f4b3c;
                                border-bottom:1px solid #d7e2d9;
                            ">

                                <img src="https://static.3vinos.ch/logo_no_background.png"
                                     alt="3Vinos Logo"
                                     width="118"
                                     style="display:block; width:118px; max-width:118px; height:auto; margin:0 auto 16px auto; border:0; outline:none; text-decoration:none;">


                                <h1 style="
                                    margin:0;
                                    color:#203a2d;
                                    font-size:32px;
                                    line-height:1.15;
                                    font-weight:700;
                                    letter-spacing:-0.4px;
                                ">
                                    3Vinos
                                </h1>

                                <div style="width:52px; height:2px; background-color:#6f8777; margin:14px auto 12px auto;"></div>

                                <p style="
                                    margin:0;
                                    color:#4a4a4a;
                                    font-size:13px;
                                ">
                                    Ihr Online-Shop für ausgewählte Weine
                                </p>

                            </td>
                        </tr>

                        <tr>
                            <td style="padding:36px 32px;">

                                <h2 style="
                                    margin:0 0 20px;
                                    color:#203a2d;
                                    font-size:22px;
                                    font-weight:700;
                                    border-left:4px solid #2f4b3c;
                                    padding-left:12px;
                                ">
                                    Willkommen bei 3Vinos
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
                                    color:#4a4a4a;
                                ">
                                    schön, dass Sie sich bei 3Vinos registriert haben.
                                    Ihr Konto wurde erfolgreich erstellt und ist ab sofort einsatzbereit.
                                </p>

                                <div style="
                                    background-color:#edf3ee;
                                    border:1px solid #d2dfd5;
                                    border-radius:10px;
                                    padding:20px 22px;
                                    margin:28px 0;
                                ">

                                    <p style="
                                        margin:0;
                                        font-size:14px;
                                        line-height:1.7;
                                        color:#2f4b3c;
                                    ">
                                        Entdecken Sie ab jetzt unsere Auswahl an sorgfältig
                                        ausgewählten Weinen und finden Sie Ihre neuen Favoriten.
                                    </p>

                                </div>

                                <p style="
                                    margin:0 0 28px;
                                    font-size:14px;
                                    line-height:1.6;
                                    color:#4a4a4a;
                                ">
                                    Bei Fragen zu Ihrer Bestellung oder Ihrem Konto steht Ihnen
                                    unser Support jederzeit zur Verfügung.
                                </p>

                                <div style="
                                    background-color:#f7faf7;
                                    border:1px solid #dbe5dd;
                                    border-left:3px solid #78907f;
                                    border-radius:8px;
                                    padding:16px 18px;
                                ">

                                    <p style="
                                        margin:0;
                                        font-size:13px;
                                        line-height:1.6;
                                        color:#6a6a6a;
                                    ">
                                        <strong style="color:#2f4b3c;">
                                            Sicherheitshinweis:
                                        </strong>
                                        Teilen Sie Ihre Zugangsdaten niemals mit anderen Personen.
                                        Mitarbeitende von 3Vinos werden Sie niemals nach Ihrem Passwort fragen.
                                    </p>

                                </div>

                            </td>
                        </tr>

                        <tr>
                            <td style="
                                background-color:#2f4b3c;
                                padding:24px 32px;
                                text-align:center;
                                border-top:1px solid #263f34;
                            ">

                                <p style="
                                    margin:0 0 6px;
                                    font-size:13px;
                                    font-weight:700;
                                    color:#ffffff;
                                    letter-spacing:0.04em;
                                ">
                                    3Vinos
                                </p>

                                <p style="
                                    margin:0;
                                    font-size:12px;
                                    color:#dce6df;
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

        sendMail(email, "Willkommen bei 3Vinos", html);
    }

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
            background-color:#fefaf5;
            font-family:Arial, Helvetica, sans-serif;
            color:#1a1a1a;
        ">

            <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                   style="background-color:#fefaf5; padding:40px 16px;">
                <tr>
                    <td align="center">

                        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                               style="
                                   max-width:600px;
                                   background-color:#ffffff;
                                   border-radius:16px;
                                   overflow:hidden;
                                   border:1px solid #d7e2d9;
                                   box-shadow:0 10px 32px rgba(47, 75, 60, 0.10);
                               ">

                            <tr>
                                <td style="
                                    background-color:#f3f7f3;
                                    background-image:linear-gradient(180deg, #eaf1ec 0%%, #f7f1e8 58%%, #fefaf5 100%%);
                                    padding:40px 32px 34px;
                                    text-align:center;
                                    border-top:6px solid #2f4b3c;
                                    border-bottom:1px solid #d7e2d9;
                                ">

                                    <img src="https://static.3vinos.ch/logo_no_background.png"
                                     alt="3Vinos Logo"
                                     width="118"
                                     style="display:block; width:118px; max-width:118px; height:auto; margin:0 auto 16px auto; border:0; outline:none; text-decoration:none;">


                                    <h1 style="
                                        margin:0;
                                        color:#203a2d;
                                        font-size:32px;
                                        line-height:1.15;
                                        font-weight:700;
                                        letter-spacing:-0.4px;
                                    ">
                                        3Vinos
                                    </h1>

                                    <div style="width:52px; height:2px; background-color:#6f8777; margin:14px auto 12px auto;"></div>

                                    <p style="
                                    margin:0;
                                    color:#4a4a4a;
                                    font-size:13px;
                                ">
                                    Ihr Online-Shop für ausgewählte Weine
                                </p>

                                </td>
                            </tr>

                            <tr>
                                <td style="padding:36px 32px;">

                                    <h2 style="
                                        margin:0 0 20px;
                                        color:#203a2d;
                                        font-size:22px;
                                        font-weight:700;
                                    border-left:4px solid #2f4b3c;
                                    padding-left:12px;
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
                                        color:#4a4a4a;
                                    ">
                                        Ihre Bestellung wurde erfolgreich storniert.
                                    </p>

                                    <div style="
                                        background-color:#edf3ee;
                                        border:1px solid #d2dfd5;
                                        border-radius:10px;
                                        padding:20px 22px;
                                        margin:28px 0;
                                    ">

                                        <p style="
                                            margin:0;
                                            font-size:14px;
                                            line-height:1.7;
                                            color:#2f4b3c;
                                        ">
                                            Der bereits bezahlte Betrag wird über die ursprünglich verwendete Zahlungsmethode zurückerstattet.
                                            Die Rückerstattung erfolgt in der Regel innerhalb der nächsten Werktage.
                                        </p>

                                    </div>

                                    <p style="
                                        margin:0 0 18px;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#4a4a4a;
                                    ">
                                        Je nach Zahlungsanbieter oder Bank kann es etwas dauern,
                                        bis der Betrag auf Ihrem Konto sichtbar ist.
                                    </p>

                                    <p style="
                                        margin:0;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#4a4a4a;
                                    ">
                                        Vielen Dank für Ihren Einkauf bei 3Vinos.
                                    </p>

                                </td>
                            </tr>

                            <tr>
                                <td style="
                                    background-color:#2f4b3c;
                                    padding:24px 32px;
                                    text-align:center;
                                    border-top:1px solid #263f34;
                                ">

                                    <p style="
                                        margin:0 0 6px;
                                        font-size:13px;
                                        font-weight:700;
                                        color:#ffffff;
                                        letter-spacing:0.04em;
                                    ">
                                        3Vinos
                                    </p>

                                    <p style="
                                        margin:0;
                                        font-size:12px;
                                        color:#dce6df;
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
                        background-color:#fdf1e4;
                        border:1px solid #ead8c2;
                        border-radius:8px;
                        font-size:26px;
                        font-weight:700;
                        color:#2f4b3c;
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
            background-color:#fefaf5;
            font-family:Arial, Helvetica, sans-serif;
            color:#1a1a1a;
        ">

            <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                   style="background-color:#fefaf5; padding:40px 16px;">
                <tr>
                    <td align="center">

                        <table width="100%%" cellpadding="0" cellspacing="0" border="0"
                               style="
                                   max-width:600px;
                                   background-color:#ffffff;
                                   border-radius:16px;
                                   overflow:hidden;
                                   border:1px solid #d7e2d9;
                                   box-shadow:0 10px 32px rgba(47, 75, 60, 0.10);
                               ">

                            <tr>
                                <td style="
                                    background-color:#f3f7f3;
                                    background-image:linear-gradient(180deg, #eaf1ec 0%%, #f7f1e8 58%%, #fefaf5 100%%);
                                    padding:40px 32px 34px;
                                    text-align:center;
                                    border-top:6px solid #2f4b3c;
                                    border-bottom:1px solid #d7e2d9;
                                ">

                                    <img src="https://static.3vinos.ch/logo_no_background.png"
                                     alt="3Vinos Logo"
                                     width="118"
                                     style="display:block; width:118px; max-width:118px; height:auto; margin:0 auto 16px auto; border:0; outline:none; text-decoration:none;">


                                    <h1 style="
                                        margin:0;
                                        color:#203a2d;
                                        font-size:32px;
                                        line-height:1.15;
                                        font-weight:700;
                                        letter-spacing:-0.4px;
                                    ">
                                        3Vinos
                                    </h1>

                                    <div style="width:52px; height:2px; background-color:#6f8777; margin:14px auto 12px auto;"></div>

                                    <p style="
                                    margin:0;
                                    color:#4a4a4a;
                                    font-size:13px;
                                ">
                                    Ihr Online-Shop für ausgewählte Weine
                                </p>

                                </td>
                            </tr>

                            <tr>
                                <td style="padding:36px 32px;">

                                    <h2 style="
                                        margin:0 0 20px;
                                        color:#203a2d;
                                        font-size:22px;
                                        font-weight:700;
                                    border-left:4px solid #2f4b3c;
                                    padding-left:12px;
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
                                        color:#4a4a4a;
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
                                        color:#4a4a4a;
                                        text-align:center;
                                    ">
                                        Der Code ist
                                        <strong style="color:#2f4b3c;">
                                            10 Minuten gültig
                                        </strong>.
                                    </p>

                                    <p style="
                                        margin:0 0 28px;
                                        font-size:14px;
                                        line-height:1.6;
                                        color:#4a4a4a;
                                    ">
                                        Falls Sie diese Stornierung nicht angefordert haben,
                                        können Sie diese E-Mail einfach ignorieren.
                                        Ihre Bestellung bleibt unverändert bestehen.
                                    </p>

                                    <div style="
                                        background-color:#f7faf7;
                                        border:1px solid #dbe5dd;
                                        border-left:3px solid #78907f;
                                        border-radius:8px;
                                        padding:16px 18px;
                                    ">

                                        <p style="
                                            margin:0;
                                            font-size:13px;
                                            line-height:1.6;
                                            color:#6a6a6a;
                                        ">
                                            <strong style="color:#2f4b3c;">
                                                Sicherheitshinweis:
                                            </strong>
                                            Geben Sie diesen Code niemals an andere Personen weiter.
                                            Mitarbeitende von 3Vinos werden Sie niemals nach diesem Code fragen.
                                        </p>

                                    </div>

                                </td>
                            </tr>

                            <tr>
                                <td style="
                                    background-color:#2f4b3c;
                                    padding:24px 32px;
                                    text-align:center;
                                    border-top:1px solid #263f34;
                                ">

                                    <p style="
                                        margin:0 0 6px;
                                        font-size:13px;
                                        font-weight:700;
                                        color:#ffffff;
                                        letter-spacing:0.04em;
                                    ">
                                        3Vinos
                                    </p>

                                    <p style="
                                        margin:0;
                                        font-size:12px;
                                        color:#dce6df;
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
            helper.setFrom(mailFrom, "3Vinos");


            helper.setText(htmlBody, true);

            mailSender.send(message);

        } catch (MessagingException e) {
            throw new IllegalStateException("Could not send mail!", e);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

}