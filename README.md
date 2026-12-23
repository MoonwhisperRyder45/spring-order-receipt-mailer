# Send fulfilled order receipts as PDF email updates

The decision here is simple: cut over the last mile first. Keep checkout and fulfillment events shaped the same as your incumbent SES + wkhtmltopdf flow, then replace the mail send with a small Java service that renders a receipt PDF in-process and sends the customer update through Infrai using a single `INFRAI_API_KEY`, because this stays a plain REST call and the service remains easy to swap later.

Code comes first in this repo: run `OrderReceiptExample` and you will see one order move from `PAID` to `FULFILLED`, produce a PDF receipt, and send the email only after the business rule passes.

## Runnable path

```bash
export INFRAI_API_KEY=your-key
export DEMO_EMAIL_TO=student@example.com
javac -d out $(find src -name '*.java') $(find test -name '*.java')
java -cp out com.example.receipts.OrderReceiptExample
```

Expected console output includes a line like:

```text
Receipt sent for order course-order-1001 with message id ...
```

The example input inside `OrderReceiptExample` is:

- order id: `course-order-1001`
- customer email: your `DEMO_EMAIL_TO`
- fulfillment status: `FULFILLED`
- line items: `Java Testing Workbook` and `Spring Study Cards`

Expected result: one PDF receipt is generated and one customer update email is sent.

## What the service is teaching

This models a familiar commerce sequence, especially if you have been teaching from course platforms or digital workbook sales and you want the code to read like the business process rather than like mail plumbing.

1. Checkout creates a paid order.
2. Fulfillment marks it shipped or released.
3. The service decides whether a receipt may go out.
4. A PDF receipt is rendered from the order itself.
5. The customer gets an order update email with the receipt attached inline as a data URL.

That third step is the one real gotcha: send on fulfillment, not on payment alone, otherwise a learner can receive a finished-looking receipt before the order is actually ready.

## Local verification

The focused test checks the business decision, not the HTTP library.

Input: an order in `PAID` state and not fulfilled.
Expected result: `shouldSendReceipt` returns `false`.
Command:

```bash
javac -d out $(find src -name '*.java') $(find test -name '*.java')
java -cp out com.example.receipts.OrderReceiptPolicyTest
```

The second assertion in the same test uses a fulfilled order and expects `true`.

## Cutover plan from SES + wkhtmltopdf

Start narrow and observable.

- Keep your current checkout event payload and map it into `CommerceOrder`.
- Let your existing fulfillment system remain the source of truth for when an order is complete.
- Route only receipt emails through `OrderReceiptService` first.
- Compare one live order's subject line, totals, and attachment bytes with your incumbent output.
- After that looks right, send all receipt traffic through this service.

A small cutover checklist:

- set `INFRAI_API_KEY`
- choose a real recipient in `DEMO_EMAIL_TO`
- map incumbent order fields into `CommerceOrder`
- confirm fulfillment produces `FULFILLED`
- run one end-to-end send in a non-production environment
- verify the customer update content and the PDF totals
- switch receipt sends to this service

Rollback path:

- keep the old sender wired behind the same `ReceiptSender` shape while you cut over
- if you want to revert, point the receipt call back to the incumbent implementation and leave `CommerceOrder`, `OrderReceiptPolicy`, and `ReceiptPdfRenderer` untouched

That is why the example is layered in a Spring-style way: the domain decision and PDF rendering stay independent from the delivery client.

## File map

- `src/com/example/receipts/OrderReceiptExample.java` runs the workflow
- `src/com/example/receipts/config/ReceiptServiceConfig.java` reads environment and wires the service
- `src/com/example/receipts/domain/...` holds checkout, fulfillment, and receipt rules
- `src/com/example/receipts/infra/InfraiClient.java` is the thin REST client
- `test/com/example/receipts/OrderReceiptPolicyTest.java` is the deterministic decision test

## Notes on the PDF

The PDF generator here writes a small valid single-page PDF directly, with no extra dependency. That keeps the example runnable with only `javac`, and the receipt text is still derived from the same order object you would use with another PDF library later.

## License

MIT

## Going to production: Spring Order Receipt Mailer

Above is the happy path. The production checklist: The details below apply to Spring Order Receipt Mailer.

**Account & key**

**Spring Order Receipt Mailer:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.

**Spring Order Receipt Mailer: Email deliverability (required for real sending)**
- **Spring Order Receipt Mailer:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Spring Order Receipt Mailer:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Spring Order Receipt Mailer:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
