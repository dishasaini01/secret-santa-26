package com.dearstranger.service;

import com.dearstranger.config.AppProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

@Service
public class EmailTemplateService {

    public static final String CHRISTMAS_SUBJECT = "Someone left a little Christmas magic for you. \uD83C\uDF84";

    private final AppProperties properties;

    public EmailTemplateService(AppProperties properties) {
        this.properties = properties;
    }

    public String buildLetterUrl(String deliveryToken) {
        String baseUrl = properties.getPublicUrl();
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/letter/" + deliveryToken;
    }

    public String renderHtml(String letterContent, String optionalNoteToSelf, String deliveryToken) {
        String escapedLetter = HtmlUtils.htmlEscape(letterContent).replace("\n", "<br/>");
        String letterUrl = HtmlUtils.htmlEscape(buildLetterUrl(deliveryToken));

        String noteSection = "";
        if (optionalNoteToSelf != null && !optionalNoteToSelf.isBlank()) {
            String escapedNote = HtmlUtils.htmlEscape(optionalNoteToSelf).replace("\n", "<br/>");
            noteSection = """
                    <div style="margin-top:24px;padding:16px 18px;background-color:#EFE4D3;border-left:3px solid #D96B63;border-radius:8px;">
                      <p style="margin:0 0 6px 0;font-size:12px;letter-spacing:0.08em;text-transform:uppercase;color:#6D5A4C;font-weight:600;">
                        A quiet note you left for yourself
                      </p>
                      <p style="margin:0;font-size:14px;line-height:1.6;color:#2E4538;font-style:italic;">
                        %s
                      </p>
                    </div>
                    """.formatted(escapedNote);
        }

        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8" />
                  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
                  <title>%s</title>
                </head>
                <body style="margin:0;padding:0;background-color:#193A2B;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Helvetica,Arial,sans-serif;color:#193A2B;">
                  <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background-color:#193A2B;padding:36px 16px;">
                    <tr>
                      <td align="center">
                        <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="max-width:560px;">
                          <tr>
                            <td style="padding:0 4px 18px 4px;">
                              <span style="font-size:20px;font-weight:700;color:#F7F0E4;letter-spacing:-0.02em;">dear stranger.</span>
                              <span style="float:right;font-size:11px;letter-spacing:0.12em;color:#C8D8CE;padding-top:5px;">DECEMBER 25 &#10035;</span>
                            </td>
                          </tr>
                          <tr>
                            <td style="background-color:#F6EFE2;border-radius:18px;padding:34px 28px;box-shadow:0 16px 40px rgba(0,0,0,0.22);">
                              <p style="margin:0 0 14px 0;font-size:24px;font-weight:700;color:#193A2B;">Dear stranger,</p>
                              <div style="background-color:#FFFFFF;border-radius:12px;padding:24px;border:1px solid #E7DCCB;">
                                <p style="margin:0;font-size:16px;line-height:1.75;color:#22382C;">%s</p>
                              </div>
                              %s
                              <div style="margin-top:26px;text-align:center;">
                                <a href="%s" style="display:inline-block;background-color:#193A2B;color:#F6EFE2;text-decoration:none;font-weight:600;font-size:15px;padding:13px 24px;border-radius:10px;">
                                  Open on stationery &amp; leave a quiet thank-you
                                </a>
                              </div>
                              <p style="margin:22px 0 0 0;font-size:12px;line-height:1.6;color:#5D6D63;text-align:center;">
                                No sender name. No reply thread. Just a little human kindness across the world.
                              </p>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:20px 8px 0 8px;text-align:center;font-size:12px;line-height:1.6;color:#AFC4B7;">
                              You received this because you wrote a letter to a stranger this December.
                              All email addresses and letters are permanently deleted after our seasonal retention date.
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(HtmlUtils.htmlEscape(CHRISTMAS_SUBJECT), escapedLetter, noteSection, letterUrl);
    }

    public String renderPlainText(String letterContent, String optionalNoteToSelf, String deliveryToken) {
        StringBuilder sb = new StringBuilder();
        sb.append("dear stranger. — December 25\n\n");
        sb.append("Someone left a little Christmas magic for you.\n");
        sb.append("--------------------------------------------------\n\n");
        sb.append(letterContent).append("\n\n");
        if (optionalNoteToSelf != null && !optionalNoteToSelf.isBlank()) {
            sb.append("--------------------------------------------------\n");
            sb.append("A quiet note you left for yourself:\n");
            sb.append(optionalNoteToSelf).append("\n\n");
        }
        sb.append("--------------------------------------------------\n");
        sb.append("Read on digital stationery & send an anonymous thank-you:\n");
        sb.append(buildLetterUrl(deliveryToken)).append("\n\n");
        sb.append("No sender information. No recipient information. Just kindness.\n");
        return sb.toString();
    }
}
