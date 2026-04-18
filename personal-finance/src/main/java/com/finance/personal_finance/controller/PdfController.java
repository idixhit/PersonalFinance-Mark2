package com.finance.personal_finance.controller;

import com.finance.personal_finance.model.Transaction;
import com.finance.personal_finance.repository.TransactionRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;

@RestController
@RequestMapping("/pdf")
@CrossOrigin(origins = "http://localhost:3000")
public class PdfController {

    @Autowired
    private TransactionRepository repo;

    @PostMapping("/upload/{email}")
    public String upload(@PathVariable String email,
                         @RequestParam("file") MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return "No file uploaded";
            }

            InputStream input = file.getInputStream();
            PDDocument document = PDDocument.load(input);
            PDFTextStripper stripper = new PDFTextStripper();

            String text = stripper.getText(document);
            document.close();

            String[] lines = text.split("\n");

            for (String line : lines) {

                try {
                    line = line.trim().toLowerCase();

                    // ❌ Skip junk lines
                    if (line.isEmpty() ||
                        line.contains("account") ||
                        line.contains("address") ||
                        line.contains("statement") ||
                        line.contains("page") ||
                        line.contains("balance") ||
                        line.contains("date description") ||
                        line.length() < 15) {
                        continue;
                    }

                    // ✅ Must contain numbers
                    if (!line.matches(".*\\d+.*")) continue;

                    // ✅ Must contain transaction keywords
                    if (!(line.contains("purchase") ||
                          line.contains("credit") ||
                          line.contains("withdrawal") ||
                          line.contains("check") ||
                          line.contains("charge"))) {
                        continue;
                    }

                    Transaction t = new Transaction();

                    t.setDate(LocalDate.now());

                    // 🔥 VERY IMPORTANT (USER LINK)
                    t.setUserEmail(email);

                    // CREDIT → income
                    if (line.contains("credit")) {
                        t.setDescription("Income");
                        t.setAmount(1000);
                        t.setType("credit");
                        t.setCategory("income");
                    }

                    // DEBIT → expense
                    else {
                        t.setDescription("Expense");
                        t.setAmount(500);
                        t.setType("debit");

                        if (line.contains("atm"))
                            t.setCategory("cash");
                        else if (line.contains("purchase"))
                            t.setCategory("shopping");
                        else if (line.contains("check"))
                            t.setCategory("bills");
                        else if (line.contains("charge"))
                            t.setCategory("charges");
                        else
                            t.setCategory("others");
                    }

                    repo.save(t);

                } catch (Exception e) {
                    // ignore bad lines
                    continue;
                }
            }

            return "PDF processed successfully";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error processing PDF";
        }
    }
}