package com.gusgraujo.atsoptimizer.infrastructure.email;

import com.gusgraujo.atsoptimizer.application.port.EmailPort;
import com.gusgraujo.atsoptimizer.domain.user.UserNamePolicy;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ResendEmailService implements EmailPort {

    private static final Logger log = LoggerFactory.getLogger(ResendEmailService.class);
    private static final String SUPPORT_EMAIL = "contato@example.com";
    private static final String DASHBOARD_URL = "http://localhost:3000/dashboard";

    private final WebClient.Builder webClientBuilder;

    @Value("${resend.api-key:}")
    private String resendApiKey;

    @Value("${resend.base-url:https://api.resend.com}")
    private String resendBaseUrl;

    @Value("${app.email.from:" + SUPPORT_EMAIL + "}")
    private String fromEmail;

    @Override
    public void sendPasswordReset(String toEmail, String resetLink) {
        String subject = "CV Striker - redefinicao de senha";
        String html = """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <body style="margin:0;padding:0;background:#f7f5fc;font-family:system-ui,sans-serif">
                  <table width="100%%" cellpadding="0" cellspacing="0">
                    <tr><td align="center" style="padding:40px 16px">
                      <table width="560" cellpadding="0" cellspacing="0" style="max-width:560px;width:100%%">
                        <tr><td style="background:#6b4fff;border-radius:12px 12px 0 0;padding:28px 32px">
                          <p style="margin:0;color:#fff;font-size:20px;font-weight:700;letter-spacing:-.02em">CV Striker</p>
                          <p style="margin:6px 0 0;color:rgba(255,255,255,.75);font-size:13px">Seu curriculo no ringue, a vaga no corner.</p>
                        </td></tr>
                        <tr><td style="background:#fff;padding:32px;border:1px solid #d9d2ee;border-top:none;border-radius:0 0 12px 12px">
                          <h2 style="margin:0 0 12px;font-size:22px;color:#24164b;font-weight:700">Redefinicao de senha</h2>
                          <p style="margin:0 0 24px;color:#62568f;font-size:15px;line-height:1.6">
                            Recebemos uma solicitacao para redefinir a senha da sua conta.<br>
                            Clique no botao abaixo para criar uma nova senha. O link expira em <strong>1 hora</strong>.
                          </p>
                          <table cellpadding="0" cellspacing="0" style="margin-bottom:28px">
                            <tr><td style="background:#6b4fff;border-radius:10px">
                              <a href="%s" style="display:inline-block;padding:14px 28px;color:#fff;font-size:15px;font-weight:600;text-decoration:none">
                                Criar nova senha ->
                              </a>
                            </td></tr>
                          </table>
                          <p style="margin:0 0 8px;color:#988cc2;font-size:13px">
                            Se o botao nao funcionar, copie e cole este link no navegador:
                          </p>
                          <p style="margin:0 0 28px;word-break:break-all">
                            <a href="%s" style="color:#6b4fff;font-size:13px">%s</a>
                          </p>
                          <hr style="border:none;border-top:1px solid #d9d2ee;margin:0 0 20px">
                          <p style="margin:0;color:#988cc2;font-size:12px;line-height:1.6">
                            Se voce nao solicitou a redefinicao, ignore este e-mail e sua senha permanecera a mesma.<br>
                            Duvidas? Escreva para <a href="mailto:%s" style="color:#6b4fff">%s</a>
                          </p>
                        </td></tr>
                      </table>
                    </td></tr>
                  </table>
                </body>
                </html>
                """.formatted(resetLink, resetLink, resetLink, SUPPORT_EMAIL, SUPPORT_EMAIL);

        sendHtml(toEmail, subject, html, "password-reset");
    }

    @Override
    public void sendWelcome(String toEmail, String name) {
        String normalizedName = UserNamePolicy.normalizePersistedName(name, toEmail);
        String firstName = normalizedName == null ? "pessoal" : normalizedName.split("\\s+")[0];
        String subject = firstName.equals("pessoal")
                ? "Sua conta no CV Striker esta pronta"
                : firstName + ", sua conta no CV Striker esta pronta";

        String html = """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width,initial-scale=1">
                  <meta name="color-scheme" content="light">
                </head>
                <body style="margin:0;padding:0;background-color:#faf6f0;font-family:Helvetica Neue,Helvetica,Arial,sans-serif;-webkit-font-smoothing:antialiased">

                  <!-- Wrapper -->
                  <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0">
                    <tr>
                      <td align="center" style="padding:40px 16px 48px">

                        <!-- Card -->
                        <table role="presentation" width="560" cellpadding="0" cellspacing="0" border="0" style="max-width:560px;width:100%%">

                          <!-- Logo header -->
                          <tr>
                            <td align="center" style="padding:0 0 24px">
                              <img src="http://localhost:3000/Logo.png"
                                   alt="CV Striker"
                                   width="140"
                                   style="display:block;height:auto;border:0;max-width:140px">
                            </td>
                          </tr>

                          <!-- Hero band -->
                          <tr>
                            <td style="background:#ff6b47;border-radius:16px 16px 0 0;padding:32px 36px 28px">
                              <p style="margin:0 0 6px;color:#fff;font-size:11px;font-weight:700;letter-spacing:.12em;text-transform:uppercase">Bem-vindo ao ringue</p>
                              <h1 style="margin:0;color:#fff;font-size:26px;font-weight:800;line-height:1.25">
                                Ola, %s!<br>Sua conta esta pronta.
                              </h1>
                            </td>
                          </tr>

                          <!-- Body -->
                          <tr>
                            <td style="background:#ffffff;border-radius:0 0 16px 16px;padding:32px 36px 36px;border:1px solid #ede8e0;border-top:none">

                              <!-- Intro -->
                              <p style="margin:0 0 28px;color:#4a3728;font-size:15px;line-height:1.7">
                                75%% dos curriculos sao eliminados antes de um recrutador humano ler a primeira linha &mdash;
                                nao por falta de experiencia, mas por incompatibilidade com o filtro automatico ATS.
                                O CV Striker foi feito para acabar com isso.
                              </p>

                              <!-- Divider label -->
                              <p style="margin:0 0 16px;color:#ff6b47;font-size:11px;font-weight:700;letter-spacing:.1em;text-transform:uppercase">
                                Tres passos para sua primeira analise
                              </p>

                              <!-- Steps -->
                              <table role="presentation" width="100%%" cellpadding="0" cellspacing="0" border="0" style="margin-bottom:32px">

                                <tr>
                                  <td style="padding:14px 18px;background:#faf6f0;border-radius:12px;border-left:4px solid #ff6b47">
                                    <table role="presentation" cellpadding="0" cellspacing="0" border="0">
                                      <tr>
                                        <td style="width:28px;vertical-align:top">
                                          <span style="display:inline-block;width:24px;height:24px;background:#ff6b47;border-radius:50%%;text-align:center;line-height:24px;color:#fff;font-size:12px;font-weight:800">1</span>
                                        </td>
                                        <td style="padding-left:12px;vertical-align:top">
                                          <p style="margin:0;color:#2d1f15;font-size:14px;font-weight:700;line-height:1.4">Cole a descricao da vaga que voce quer</p>
                                          <p style="margin:4px 0 0;color:#7a6558;font-size:13px;line-height:1.5">Qualquer vaga do LinkedIn, Gupy ou Indeed funciona.</p>
                                        </td>
                                      </tr>
                                    </table>
                                  </td>
                                </tr>

                                <tr><td style="height:10px"></td></tr>

                                <tr>
                                  <td style="padding:14px 18px;background:#faf6f0;border-radius:12px;border-left:4px solid #f5a623">
                                    <table role="presentation" cellpadding="0" cellspacing="0" border="0">
                                      <tr>
                                        <td style="width:28px;vertical-align:top">
                                          <span style="display:inline-block;width:24px;height:24px;background:#f5a623;border-radius:50%%;text-align:center;line-height:24px;color:#fff;font-size:12px;font-weight:800">2</span>
                                        </td>
                                        <td style="padding-left:12px;vertical-align:top">
                                          <p style="margin:0;color:#2d1f15;font-size:14px;font-weight:700;line-height:1.4">Faca upload do seu curriculo em PDF</p>
                                          <p style="margin:4px 0 0;color:#7a6558;font-size:13px;line-height:1.5">O sistema le o conteudo, nao o design. PDFs de qualquer editor funcionam.</p>
                                        </td>
                                      </tr>
                                    </table>
                                  </td>
                                </tr>

                                <tr><td style="height:10px"></td></tr>

                                <tr>
                                  <td style="padding:14px 18px;background:#faf6f0;border-radius:12px;border-left:4px solid #5a8a6a">
                                    <table role="presentation" cellpadding="0" cellspacing="0" border="0">
                                      <tr>
                                        <td style="width:28px;vertical-align:top">
                                          <span style="display:inline-block;width:24px;height:24px;background:#5a8a6a;border-radius:50%%;text-align:center;line-height:24px;color:#fff;font-size:12px;font-weight:800">3</span>
                                        </td>
                                        <td style="padding-left:12px;vertical-align:top">
                                          <p style="margin:0;color:#2d1f15;font-size:14px;font-weight:700;line-height:1.4">Veja seu score e os gaps especificos</p>
                                          <p style="margin:4px 0 0;color:#7a6558;font-size:13px;line-height:1.5">Quais keywords estao faltando, o que reescrever e onde voce esta perdendo pontos.</p>
                                        </td>
                                      </tr>
                                    </table>
                                  </td>
                                </tr>

                              </table>

                              <!-- CTA -->
                              <table role="presentation" cellpadding="0" cellspacing="0" border="0" style="margin-bottom:32px">
                                <tr>
                                  <td style="background:#ff6b47;border-radius:12px;box-shadow:0 4px 14px rgba(255,107,71,.35)">
                                    <a href="%s"
                                       style="display:inline-block;padding:16px 32px;color:#ffffff;font-size:15px;font-weight:700;text-decoration:none;letter-spacing:.01em">
                                      Fazer minha primeira analise &rarr;
                                    </a>
                                  </td>
                                </tr>
                              </table>

                              <!-- Divider -->
                              <hr style="border:none;border-top:1px solid #ede8e0;margin:0 0 24px">

                              <!-- Footer note -->
                              <p style="margin:0;color:#a0897a;font-size:12px;line-height:1.7">
                                Duvidas sobre como funciona o score?
                                Escreva para <a href="mailto:%s" style="color:#ff6b47;text-decoration:none;font-weight:600">%s</a> &mdash; respondemos em ate 24h.
                              </p>

                            </td>
                          </tr>

                          <!-- Bottom spacer + legal -->
                          <tr>
                            <td align="center" style="padding:24px 0 0">
                              <p style="margin:0;color:#c4b5a8;font-size:11px;line-height:1.6">
                                CV Striker &bull; contato@example.com &bull;
                                <a href="http://localhost:3000" style="color:#c4b5a8;text-decoration:none">example.com</a>
                              </p>
                            </td>
                          </tr>

                        </table>
                      </td>
                    </tr>
                  </table>

                </body>
                </html>
                """.formatted(firstName, DASHBOARD_URL, SUPPORT_EMAIL, SUPPORT_EMAIL);

        try {
            sendHtml(toEmail, subject, html, "welcome");
        } catch (Exception e) {
            log.warn("Welcome email failed for {} but registration was not affected", toEmail, e);
        }
    }

    @Override
    public void sendEmailConfirmation(String toEmail, String name, String confirmLink) {
        String normalizedName = UserNamePolicy.normalizePersistedName(name, toEmail);
        String firstName = normalizedName == null ? "pessoal" : normalizedName.split("\\s+")[0];
        String subject = "CV Striker - confirme seu e-mail";

        String html = """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <body style="margin:0;padding:0;background:#faf6f0;font-family:Helvetica Neue,Helvetica,Arial,sans-serif">
                  <table width="100%%" cellpadding="0" cellspacing="0">
                    <tr><td align="center" style="padding:40px 16px">
                      <table width="560" cellpadding="0" cellspacing="0" style="max-width:560px;width:100%%">
                        <tr><td style="background:#ff6b47;border-radius:12px 12px 0 0;padding:28px 32px">
                          <p style="margin:0;color:#fff;font-size:20px;font-weight:800;letter-spacing:-.02em">CV Striker</p>
                          <p style="margin:6px 0 0;color:rgba(255,255,255,.85);font-size:13px">Confirme seu e-mail para ativar a conta.</p>
                        </td></tr>
                        <tr><td style="background:#fff;padding:32px;border:1px solid #ede8e0;border-top:none;border-radius:0 0 12px 12px">
                          <h2 style="margin:0 0 12px;font-size:22px;color:#2d1f15;font-weight:700">Ola, %s!</h2>
                          <p style="margin:0 0 24px;color:#4a3728;font-size:15px;line-height:1.6">
                            Recebemos seu cadastro no CV Striker. Para ativar sua conta e comecar a usar, clique no botao abaixo.<br>
                            O link expira em <strong>24 horas</strong>.
                          </p>
                          <table cellpadding="0" cellspacing="0" style="margin-bottom:28px">
                            <tr><td style="background:#ff6b47;border-radius:10px">
                              <a href="%s" style="display:inline-block;padding:14px 28px;color:#fff;font-size:15px;font-weight:700;text-decoration:none">
                                Confirmar e-mail -&gt;
                              </a>
                            </td></tr>
                          </table>
                          <p style="margin:0 0 8px;color:#7a6558;font-size:13px">
                            Se o botao nao funcionar, copie e cole este link no navegador:
                          </p>
                          <p style="margin:0 0 28px;word-break:break-all">
                            <a href="%s" style="color:#ff6b47;font-size:13px">%s</a>
                          </p>
                          <hr style="border:none;border-top:1px solid #ede8e0;margin:0 0 20px">
                          <p style="margin:0;color:#a0897a;font-size:12px;line-height:1.6">
                            Se voce nao criou essa conta, ignore este e-mail.<br>
                            Duvidas? Escreva para <a href="mailto:%s" style="color:#ff6b47">%s</a>
                          </p>
                        </td></tr>
                      </table>
                    </td></tr>
                  </table>
                </body>
                </html>
                """.formatted(firstName, confirmLink, confirmLink, confirmLink, SUPPORT_EMAIL, SUPPORT_EMAIL);

        sendHtml(toEmail, subject, html, "email-confirmation");
    }

    private void sendHtml(String to, String subject, String html, String type) {
        ensureConfigured();

        Map<String, Object> payload = Map.of(
                "from", "CV Striker <" + resolveFromEmail() + ">",
                "to", List.of(to),
                "reply_to", SUPPORT_EMAIL,
                "subject", subject,
                "html", html
        );

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClientBuilder
                    .baseUrl(resendBaseUrl)
                    .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + resendApiKey.trim())
                    .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .build()
                    .post()
                    .uri("/emails")
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            log.info("Email [{}] sent to: {} id={}", type, to, response != null ? response.get("id") : "unknown");
        } catch (Exception e) {
            log.error("Failed to send [{}] email via Resend to: {}", type, to, e);
            throw new RuntimeException("Falha ao enviar e-mail: " + type, e);
        }
    }

    private void ensureConfigured() {
        if (resendApiKey == null || resendApiKey.isBlank()) {
            throw new IllegalStateException("RESEND_API_KEY nao configurada no backend.");
        }
    }

    private String resolveFromEmail() {
        if (fromEmail != null && !fromEmail.isBlank()) {
            return fromEmail.trim();
        }
        return SUPPORT_EMAIL;
    }
}
