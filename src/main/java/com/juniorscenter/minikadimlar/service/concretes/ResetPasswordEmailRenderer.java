package com.juniorscenter.minikadimlar.service.concretes;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;

@Service
public class ResetPasswordEmailRenderer {

    private static final String LOGO_CONTENT_ID = "minikadimlar-logo";
    private static final String LOGO_PNG_BASE64 = "iVBORw0KGgoAAAANSUhEUgAAAfEAAAIUCAYAAAAKUxXRAAAACXBIWXMAAAsTAAALEwEAmpwYAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAADDoSURBVHgB7d1bjFzlme7xr88nH7AdDDbxIRizIW5mJHdHYgebHREIJAgkkHZCBNmZfRHIJXA3BIlEIuxLyF2AGyKBknCBtzJKQiDJ5mAmkWJ7NKEdCG0z2E5ssOM2brvb3e12165nlb/26qpVVWtVrTq8Vf/fqKa7q+vUDMOz3vc7dXzpS1/KZG8OAADY8cYbb7huBfgTTzzhAACALZ0OAACYRIgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFGEOAAARhHiAAAYRYgDAGAUIQ4AgFHdDoApmZlZd+HUaTf/9+PB14VTk25hZib4Ofj9uZngMWEd/X2uY6Dfda1eGfzcvX6t67xsheu56grXtWqF61y10gGwhxAHmpwCeXZs3M0fO+7OHzzs5o8eT/oSwWvotpANfdHrhCnke67Z6Ho+t8H1Zr92r1vrADQ/QhxoQuc/POJm948H4e2Dt5YU8HPZ99JtKvtzV7Yy79mywfWP3uB6rt7gADQnQhxoEgpuVcjTb+8paIfXm9r0F/acdjN7xoJAH7ztJtebDXXa7kBzIcSBBlPFfW733oIWd7NQoJ95+VfB9/2jw24oG+iEOdAcCHGgAVRpn8tW3M1QdSehylw3whxoDoQ4UGcKwenX3wkqXKt8mA/sGHGDO0cJc6BBCHGgTuaPfuLO/tv/a9q2eSU0DDC3/0AwZq7qHEB9EeJAHah1fvbffu9akR8zP//hYVrsQJ0R4kANaXnY5Mu/bqnquxi1188fPEJVDtQRIQ7UiNrnkz/5v6bHvpPyVbkuXhTmAGqLEAdqYDZblZ75xe9Sn3neuWpFsGVq16rLXMdAX/BzlMy53A5tupDQ99rlrZ6z4KdefydYOrfy2/fQXgdqiBAHUjb92jtu6rfvuGppK9S+4a2ua93aYKMVH9yVUqBfmJhc3FRG27jWki4cPv3xz9xl372PIAdqhBAHUlRtgCu4tdVp77ZrssG90aWpe/0VwU0XBnJh4nQwGS0Yy84Gey2ovT7xzAtBRd5zdbp/DwBCHEhNNQGu/clzW5vWL+h0olnX6huCiwYf6GqD61S0NKmdr4p8+de/GrwXgPQQ4kAKKg3wvpHczmf+iNBGCQf63MFcdT67d8yl6czLvw6+EuRAeghxoEqVBLgq7+Vf/1rDwzuKugG6XcheXAQT1FIMc4IcSBchDlRhbv94ogDXbHKFdz3b5pXSBcaKb3wtCPNPn/1pam12bXqTG5/nzHKgWp0OQEWCjVx+/qvYj9c+46sf/t8mAjxMYb7mX7/rlt11SzDxrlrBGHlwUdA+6+eBWiHEgQoogDRZK87aawWfZmcvu/vLVS0Ra7SBnaNu1cP/EgwFVMtPdtNXAJUjxIEKTMU8hUwtYwVf77atrhWoKr/su990g7d+0VVL//zO/uJ3DkDlGBMHEtJENs3eLqdvZJtbfvetpqvvYoa+ssN1DvQHFzPV7AQ3s3fMdV+1NjvUMOoAJEclDiSgNnqciWyDt33RrfjGnS0Z4J7a67nd2Fa4auTWpjM+DlSCEAcS0DhuOQrwodt2uHagWeaXPfTNqoJc4+KTL8efIAjgEkIciElngpcbB2+nAPeCcfJskFczc11HmJ7bvccBSIYQB2II2uivl26jt2OAe7kJb/e5atBWB5IjxIEYyk3g0hrwdg1wT611rSWvlNrq5S6UACxFiANlqDosNRtd66a1Bhy5yW4DN424SuVOVDvsAMRDiANllKoO/TaquGToKze57nWVb6lKNQ7ER4gDJZSrwjWhqxkPMWmkjoF+t/wbX3WV0iQ3qnEgHkIcKKFUVaiJbAR4NI2PD956k6sU1TgQDyEOFFGqCtc4eLtPZCtncOdIxevHVY0zUx0ojxAHijj3p+JtdMbBy1NbfdldlU/4O7cnvXPMgVZFiANFzO6NDhHa6PH1DW+t+NQzbf7CKWdAaYQ4EEHt3Kjd2dQepo2ezNBtlY2NK8DnmOAGlESIAxFm9r4beX+lgdTOerZsrKoaB1AcIQ5EUCWeT1V4/+gNDslVep76/NHjtNSBEghxII9mRUe10qnCKzcwOlzRASkK8Nn94w5ANEIcyDMXUYVLz9UbHSqjmer92SCvBBu/AMUR4kCeqNDoGxlmRnqV+ipsqVOJA8UR4kCe+b8fL7hPS6VQHU1w61yV/EJILXWqcSAaIQ7kmT9WGOK9tNJT0bftGlcJTXADUIgQB0KiwqJny4bsmG7ySVkoVGlLvdg8BaDdEeJASNRyJia0pUct9UpmqdNOB6IR4kBI1NKy7vWVn42NQpX889TF1QUORAEKEOJASFRQdK1iVnqaqtn4BcBShDhQBpV4unoq/OfJ0aRAIUIcCMmvxKnC01fpRRGVOFCIEAdK6Fy9wiFd2r2te13yIGdMHChEiAOou66rkof4wsSkA7AUIQ6EdPazHrweqMSBdHQ7wIC5eedmL1z8/uLX3q7c1+Up5q5avWGMiddGpf9cFeT83wS4hBBHUzkz69zH2YLr5FTGnZlzbmJKoZ1xs/Oln9eX/Td5WW+HW5bN4DWD2dtQh1uXHc7uTfhvOAFRH91XMeMfSAMhjoZShX1y2rlDJzPu0CmFeMZVQiE/O5/JvdaE7sm9zprBXJhvWpP7Wk7+bmILETu4oXqVDltQiQNLEeJoiGOTzn1wPOMOnypfZVfj5HQu2Mc+zgRt93UrOty29R1BtR4l/7jRzMyMQ/o0bKETzZKu/c5wUQUsQYijblR1j5/IZMM7F671plb9Gb1/9qYKfXi9c1sv71jymK5VLCmrF1XjCy4ZQhxYihBHzSm8VQnvP1bbqjsJXUS8ecC5fUcybvuGjsUwz68QWdZUO+p6RB37CiA+Qhw1NZ5tme/7WyaogiulyWnLe51bPZSbsNbX5dyyvtz9xSaunb3YBT87m6vAFdp+/H0udCGh3715IBOE+a3XdQZtdh09OrvnYojTTq8djncFqkaIoyYmsmH5h//KZMe+k7fNFcyahKbxa31VcCdVuOzs0mto5rtC/mj2s+lzanxeYb7rPxfctdmK/J/XXpo5rfatbpwnnj7W5APVI8SRurFs2/yPHyULbwX3plUuCFFV3H3dyYM7Ll0UrBnKzVgXzWrXUjaNlSvYT7gt7mb3+8XHqxrvIsRTl78mH0ByhDhSc/ZiazpJ9a3wHr7SuW3rOmoa3KXofdetzFb+K3Pvf3LqMpf5fZ/LzOTGAHTwBsua0tdBJQ5UjRBHKtSS/u1fF2JPXNOYtiaUXXt5Y4K7FFXqZ0eH3bnde4OfOQKzNjqpxIGqEeKomiauaWJYHL7y3r6hubft79u2dTHEOQITQLMixFEVjX1rDDwOTVK7+ZoOt7yv+arvfD1bNgbtXrXUzx884tAcOBoWWIpTzFARLdN660C8AFf1feNm5+7c1mkiwL2BHaPBV231ySYjAJoRIY7EFOC/3L8QzOYuR2Pfd27rcMPr7P2rNrhzZHHy1fyxTxzSVclkwc5+xtGBMEIciSnAtWlKOasHcwGuLU4t0hKo3uzYuDAu3hxYrw8sRYgjEbXQkwS4pfZ5lKHbbgq+zu4fd0jXwrnku+Gx1A9YihBHbJqFHqeF7gO8Ueu+06T9vftGhoNKnHHxdPl1+HFRhQOFCHHEEncZmR8Db4UA95bffUtwPDnj4o3VSRUOFCDEUZb2F2/XABeNjautPjt2wKFxOqnEgQKEOErSVqqvvx/v1OfbrrM/Bl7MwM5Rd+HUpw6N08HMdKAAIY6SVIHHOUZ0+2ed2VnocS2768vMUk/RhYTb2TKpDSjEjm0oSmeBx5nIpp3Ymn0b1TRoklvmHOeLN0oXu7UBBajEEUkbumgyWxzaSrVd1PL4zOnp6eDWLpJeEDGxDShEiCPS2Mfx2+itOg5eT//4xz/cQw895J577jnXLhZYYgZUjRBHAU1mizsbvR3a6J6qZIVtGg4dOrTk5xMnTiy+R7tYmJhM9PiedVc4AEsR4igQ91hRnQfe7Pbu3RsreF999VX3yCOPuKeeeqogYL2nn346eEy1QavP9Pjjj7tdu3Yt3veZz3zGoThV4VTiQCFCHEuoCo97sMm1lzd3iL/99tvumWeeCYL3N7/5TdHHKeRfeuml4Ot7771XNMjvuOMOd88997ipqSlXjY0bN7r777/fbd++ffG+yy+/3A0ODrpSn/Gtt95KrRPQDJLMTmc8HIhGiGOJuFX45tWu6Sn0vBdffLFokIcfp4pYlfaPfvSjgop7ZGTE3XvvvUHgVkPP1wXBpk2bN7pVvyxE9e1w2+uJ4lGxGmlmS/SFZpAYfb+9rXFw+DT0ta5TNRK9f6d9Y1oWRp2OJg==";

    private final MessageSource messageSource;

    public ResetPasswordEmailRenderer(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String render(String link) throws IOException {
        Locale locale = LocaleContextHolder.getLocale();
        String template = readTemplate("templates/reset-password-email.html");

        return template
                .replace("__TITLE__", escapeHtml(msg("email.password.reset.subject", locale)))
                .replace("__HEADING__", escapeHtml(msg("email.password.reset.heading", locale)))
                .replace("__LINE_1__", escapeHtml(msg("email.password.reset.line1", locale)))
                .replace("__LINE_2__", escapeHtml(msg("email.password.reset.line2", locale)))
                .replace("__BUTTON_TEXT__", escapeHtml(msg("email.password.reset.button", locale)))
                .replace("__FOOTER__", escapeHtml(msg("email.password.reset.footer", locale)))
                .replace("__LINK__", escapeHtmlAttribute(link));
    }

    public String logoContentId() {
        return LOGO_CONTENT_ID;
    }

    public byte[] logoPngBytes() {
        return Base64.getDecoder().decode(LOGO_PNG_BASE64);
    }

    public String logoPngContentType() {
        return "image/png";
    }

    private String msg(String key, Locale locale) {
        return messageSource.getMessage(key, null, locale);
    }

    private String readTemplate(String classpathLocation) throws IOException {
        ClassPathResource resource = new ClassPathResource(classpathLocation);
        byte[] bytes = resource.getInputStream().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private String escapeHtmlAttribute(String s) {
        return escapeHtml(s);
    }
}
