package com.Hqm.MyUser.utils;


import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/**
 * @author: Hqm
 * @date: 2026/1/14 12:42
 */


@Component
public class MailUtil {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendVerificationCode(String toEmail, String code, String type) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);

        String subject = switch (type) {
            case "register" -> "【E-Commerce】注册验证码";
            case "login" -> "【E-Commerce】登录验证码";
            case "forgot" -> "【E-Commerce】重置密码验证码";
            default -> "【E-Commerce】验证码";
        };

        helper.setSubject(subject);

        String content = buildEmailContent(code, type);
        helper.setText(content, true);

        mailSender.send(message);
    }

    private String buildEmailContent(String code, String type) {
        String purpose = switch (type) {
            case "register" -> "注册";
            case "login" -> "登录";
            case "forgot" -> "重置密码";
            default -> "验证";
        };

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: #007bff; color: white; padding: 20px; text-align: center; border-radius: 5px 5px 0 0; }
                    .content { background: #f8f9fa; padding: 30px; border: 1px solid #dee2e6; }
                    .code { font-size: 32px; font-weight: bold; color: #007bff; text-align: center; margin: 20px 0; padding: 15px; background: white; border-radius: 5px; }
                    .footer { text-align: center; padding: 20px; color: #6c757d; font-size: 12px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h2>E-Commerce 验证码</h2>
                    </div>
                    <div class="content">
                        <p>您好！</p>
                        <p>您正在进行【%s】操作，您的验证码是：</p>
                        <div class="code">%s</div>
                        <p>验证码有效期为 <strong>5分钟</strong>，请尽快使用。</p>
                        <p>如果这不是您的操作，请忽略此邮件。</p>
                    </div>
                    <div class="footer">
                        <p>此邮件由系统自动发送，请勿回复。</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(purpose, code);
    }
//private String buildEmailContent(String code, String type) {
//    String purpose = switch (type) {
//        case "register" -> "注册";
//        case "login" -> "登录";
//        case "forgot" -> "重置密码";
//        default -> "验证";
//    };
//
//    return """
//        <!DOCTYPE html>
//        <html>
//        <head>
//            <meta charset="UTF-8">
//            <style>
//                body {
//                    font-family: Arial, sans-serif;
//                    line-height: 1.6;
//                    color: #333;
//                    background-color: #f4f6f8;
//                }
//                .container {
//                    max-width: 600px;
//                    margin: 0 auto;
//                    padding: 20px;
//                }
//                .header {
//                    background: #007bff;
//                    color: white;
//                    padding: 20px;
//                    text-align: center;
//                    border-radius: 5px 5px 0 0;
//                }
//                .content {
//                    background: #f8f9fa;
//                    padding: 30px;
//                    border: 1px solid #dee2e6;
//                }
//                .code {
//                    font-size: 32px;
//                    font-weight: bold;
//                    color: #007bff;
//                    text-align: center;
//                    margin: 20px 0;
//                    padding: 15px;
//                    background: white;
//                    border-radius: 5px;
//                    letter-spacing: 4px;
//                }
//                .highlight {
//                    margin: 20px 0;
//                    padding: 12px 16px;
//                    background: #fff3cd;
//                    border-left: 5px solid #ffc107;
//                    color: #856404;
//                    font-size: 14px;
//                    border-radius: 4px;
//                }
//                .footer {
//                    text-align: center;
//                    padding: 20px;
//                    color: #6c757d;
//                    font-size: 12px;
//                }
//            </style>
//        </head>
//        <body>
//            <div class="container">
//                <div class="header">
//                    <h2>E-Commerce 验证码</h2>
//                </div>
//                <div class="content">
//                    <p>您好！</p>
//                    <p>您正在进行【%s】操作，您的验证码是：</p>
//
//                    <div class="code">%s</div>
//
//                    <div class="highlight">
//                        老大，专门给你设置的，这句话只有你看得到。
//                    </div>
//
//                    <p>验证码有效期为 <strong>5 分钟</strong>，请尽快使用。</p>
//                    <p>如果这不是您的操作，请忽略此邮件。</p>
//                </div>
//                <div class="footer">
//                    <p>此邮件由系统自动发送，请勿回复。</p>
//                </div>
//            </div>
//        </body>
//        </html>
//        """.formatted(purpose, code);
//}

}