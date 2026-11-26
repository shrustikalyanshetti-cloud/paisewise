package com.example.data.repository

import com.example.data.model.EducationalArticle
import com.example.data.model.QuizQuestion

object FinancialLiteracyData {

    const val DISCLAIMER_TEXT =
        "Disclaimer: PaisaWise provides educational information and budgeting tools for financial literacy. This content does not constitute certified financial, tax, or legal advice."

    val educationalArticles = listOf(
        EducationalArticle(
            id = "budgeting",
            title = "Budgeting Fundamentals",
            subtitle = "Mastering your money flow with the 50/30/20 rule",
            iconEmoji = "📊",
            keyTakeaways = listOf(
                "A budget gives every rupee a purpose before the month begins.",
                "50% for Needs (Rent, Food, Bills), 30% for Wants, 20% for Savings.",
                "Tracking daily micro-expenses prevents end-of-month budget crunches."
            ),
            content = """
                What is a Budget?
                A budget is simply a forward-looking plan for how you spend, save, and invest your money. Rather than wondering where your money went at the end of the month, a budget tells your money where to go.
                
                The 50/30/20 Guideline:
                • 50% Needs: Unavoidable expenses necessary for survival and daily functioning, such as hostel/rent, mess fees, groceries, utility bills, and basic transport.
                • 30% Wants: Lifestyle and entertainment expenditures, including dining out, movies, gadgets, streaming subscriptions, and hobby shopping.
                • 20% Savings & Debt Repayment: Emergency fund stash, Systematic Investment Plans (SIPs), and paying down high-cost credit debt.
                
                Practical Student Tip:
                Start with a zero-friction budget. Categorize your monthly pocket money or stipend immediately upon credit. Keep fixed costs separated from weekend spending money!
            """.trimIndent()
        ),
        EducationalArticle(
            id = "saving",
            title = "The Art of Saving Habits",
            subtitle = "Pay yourself first and harness the power of compounding",
            iconEmoji = "🪙",
            keyTakeaways = listOf(
                "Saving is not what is left after spending; spending is what is left after saving.",
                "Automate savings on the day income or allowance arrives.",
                "Compounding turns small, disciplined monthly deposits into wealth over time."
            ),
            content = """
                Why Traditional Saving Often Fails:
                Most people follow the formula: Income - Expenses = Savings. When you spend first, lifestyle inflation inevitably absorbs whatever money remains.
                
                The Golden Formula:
                Income - Savings = Allowed Expenses!
                The day you receive your salary, freelance payment, or allowance, immediately transfer your savings target (e.g., 20%) into a separate savings account or liquid fund.
                
                The Magic of Compounding:
                Albert Einstein reportedly termed compound interest the eighth wonder of the world. Even ₹1,000 saved and invested monthly at 12% annual return can grow to over ₹10 Lakhs in 20 years, where more than 75% of the wealth comes purely from interest on interest.
            """.trimIndent()
        ),
        EducationalArticle(
            id = "emergency_fund",
            title = "Emergency Fund: Your Financial Shield",
            subtitle = "Surviving life's unexpected emergencies without debt",
            iconEmoji = "🛡️",
            keyTakeaways = listOf(
                "An emergency fund should cover 3 to 6 months of essential living expenses.",
                "Keep emergency reserves in high-liquidity, zero-risk accounts.",
                "Never invest your emergency fund in volatile stocks or locked real estate."
            ),
            content = """
                What Qualifies as an Emergency?
                Medical emergencies, unexpected travel for family requirements, urgent laptop repair before exams, or temporary loss of stipend/income. Flash sales, vacations, and new shoes are NEVER emergencies!
                
                How Much Do You Need?
                • Students / Young Professionals: At least 3 months of basic living costs (e.g. ₹15,000 to ₹30,000).
                • Families / Freelancers: 6 months of living expenses.
                
                Where to Park It:
                Keep 50% in a dedicated High-Interest Savings Account with UPI access and 50% in an Instant-Redemption Liquid Mutual Fund or Sweep-in Fixed Deposit (FD).
            """.trimIndent()
        ),
        EducationalArticle(
            id = "banking",
            title = "Banking & Accounts Decoded",
            subtitle = "Savings vs Current accounts, FDs, RDs, and auto-sweep",
            iconEmoji = "🏦",
            keyTakeaways = listOf(
                "Savings accounts earn modest interest (2.5% - 7%) and are meant for personal use.",
                "Current accounts offer unlimited daily transactions for businesses but earn 0% interest.",
                "Auto-sweep facilities turn idle savings balances into higher-yield Fixed Deposits."
            ),
            content = """
                Types of Bank Accounts:
                1. Savings Account: Ideal for individuals, students, and employees. Generates periodic interest and comes with debit card and net banking capabilities.
                2. Current Account: Tailored for commercial firms and traders with heavy daily transaction volumes; typically provides zero interest.
                
                Fixed Deposits (FD) vs Recurring Deposits (RD):
                • FD: Lump-sum investment locked for a fixed tenure (7 days to 10 years) at a guaranteed interest rate.
                • RD: Fixed monthly installment (e.g., ₹1,000 every month for 1 year) useful for goal-based savings.
                
                Pro Tip: Enable 'Sweep-in' on your savings account so balances exceeding a threshold automatically earn higher FD-level interest rates while remaining instantly spendable.
            """.trimIndent()
        ),
        EducationalArticle(
            id = "credit_score",
            title = "Credit Score & CIBIL Demystified",
            subtitle = "Building a 750+ score to unlock favorable loan terms",
            iconEmoji = "📈",
            keyTakeaways = listOf(
                "CIBIL score ranges from 300 to 900; a score of 750+ is considered excellent.",
                "Maintain credit card utilization below 30% of your sanctioned credit limit.",
                "A single delayed EMI or credit card payment significantly damages your credit history."
            ),
            content = """
                What is a Credit Score?
                A 3-digit numeric summary of your creditworthiness calculated by credit bureaus like CIBIL, Experian, and Equifax. Lenders use it to decide whether to approve loans/credit cards and what interest rate to charge.
                
                Key Factors Influencing Your Score:
                • Payment History (35%): Never miss a credit card bill or EMI due date.
                • Credit Utilization Ratio (30%): Keep spending under 30% of your total limit.
                • Credit History Length (15%): The older your accounts, the better.
                • Credit Mix & Inquiries (20%): Avoid applying for multiple loans simultaneously.
                
                For Students: You can build an early credit score by obtaining a secured credit card backed by a small Fixed Deposit (FD).
            """.trimIndent()
        ),
        EducationalArticle(
            id = "loans_interest",
            title = "Loans, Interest & EMI Calculation",
            subtitle = "Simple vs compound interest, flat rates vs reducing balance",
            iconEmoji = "💳",
            keyTakeaways = listOf(
                "Flat interest rates are misleading and nearly double the effective cost of reducing balance loans.",
                "Equated Monthly Installments (EMIs) consist of principal repayment plus interest.",
                "Beware of predatory Instant Loan apps charging exorbitant hidden fees."
            ),
            content = """
                The Hidden Trap: Flat Rate vs Reducing Balance:
                If an NBFC offers a loan at "10% Flat Rate", you pay interest on the original principal for the entire duration, even after repaying most of it!
                A 10% Flat Rate actually equals roughly 18% to 19% Reducing Balance Rate. Always demand the Reducing Balance Annual Percentage Rate (APR).
                
                Good Debt vs Bad Debt:
                • Good Debt: Education loans, mortgages, or investments that increase your earning capacity and appreciate over time.
                • Bad Debt: High-interest credit card rollovers (36%-42% APR) or personal loans taken for depreciating luxury gadgets and parties.
            """.trimIndent()
        ),
        EducationalArticle(
            id = "investing",
            title = "Investing Basics: SIPs & Mutual Funds",
            subtitle = "How to begin investing in Indian markets with as little as ₹500",
            iconEmoji = "🚀",
            keyTakeaways = listOf(
                "Investing beats inflation; keeping all cash in bank accounts erodes purchasing power.",
                "Systematic Investment Plans (SIPs) provide rupee cost averaging without timing the market.",
                "Index Funds tracking Nifty 50 offer low-cost, diversified exposure to India's top companies."
            ),
            content = """
                Saving vs Investing:
                Saving preserves money for the short term, but inflation (usually 5%–7% in India) quietly erodes purchasing power. Investing puts money to work in productive assets like equity mutual funds, debt funds, and gold.
                
                What is a Mutual Fund?
                A mutual fund pools money from thousands of retail investors to purchase a diversified portfolio of stocks and bonds managed by professional fund managers.
                
                Why SIP is Best for Students & Beginners:
                With a Systematic Investment Plan (SIP), you invest a set amount (e.g. ₹500/month) automatically. When markets fall, you buy more units at lower prices; when markets rise, your units appreciate. You never need to predict stock movements!
            """.trimIndent()
        ),
        EducationalArticle(
            id = "upi_safety",
            title = "UPI & Digital Payment Essentials",
            subtitle = "Everyday safety guidelines for India's unified payment ecosystem",
            iconEmoji = "⚡",
            keyTakeaways = listOf(
                "UPI PIN is required ONLY to SEND money, never to RECEIVE money.",
                "Never share your 4 or 6-digit UPI PIN or ATM PIN with anyone under any pretext.",
                "Always verify the recipient's verified Merchant/User name before approving payments."
            ),
            content = """
                The Golden Rule of UPI:
                You enter your UPI PIN ONLY when deducting money from your account. If someone tells you: "Enter your PIN to receive ₹5,000 lottery/cashback/refund", IT IS 100% A FRAUD.
                
                Safety Checklist:
                • Set a daily transaction limit in your banking app.
                • Use biometric authentication for opening UPI apps.
                • Beware of lookalike Virtual Payment Addresses (VPAs).
                • Check payment confirmation notifications directly in your bank app, not just screenshots sent by buyers.
            """.trimIndent()
        )
    )

    val fraudShieldArticles = listOf(
        EducationalArticle(
            id = "fraud_upi_request",
            title = "Fake UPI 'Collect' Request Scam",
            subtitle = "Fraudsters tricking victims into approving payment requests",
            iconEmoji = "🚨",
            keyTakeaways = listOf(
                "Entering your PIN means you are paying out money.",
                "Reject any unsolicited 'Pay' or 'Collect' prompts on PhonePe/GPay/Paytm.",
                "Block and report numbers sending fraudulent collect requests."
            ),
            content = "Detailed overview of UPI collect scams and prevention.",
            isFraudCard = true,
            scamWhatHappens = "A fraudster pretending to be a buyer on OLX, a prize organizer, or a refund agent sends a 'Collect Request' on your UPI app. They claim: 'Click pay and enter your PIN, and the money will be credited to your bank account.' The moment you enter your PIN, the amount is instantly debited from your account!",
            scamWarningSigns = "• Urgent demands to approve a notification on Google Pay, PhonePe, or Paytm.\n• Claims that receiving cashbacks or lottery winnings requires PIN verification.\n• The notification clearly says 'Pay ₹X to recipient', not 'Receive'.",
            scamHowToStaySafe = "• Memorize this rule: RECEIVING MONEY NEVER REQUIRES ENTERING A PIN OR SCANNING A QR CODE.\n• Always decline and report unexpected collect requests.\n• Educate friends and family who are new to digital payments."
        ),
        EducationalArticle(
            id = "fraud_otp_call",
            title = "OTP & Bank KYC Impersonation",
            subtitle = "Callers posing as bank managers threatening account blocks",
            iconEmoji = "📞",
            keyTakeaways = listOf(
                "No genuine bank manager or RBI official ever asks for your OTP or CVV.",
                "Banks do not perform KYC updates over unsolicited phone calls.",
                "OTP is your digital signature — sharing it grants total access."
            ),
            content = "Detailed overview of OTP theft and caller impersonation.",
            isFraudCard = true,
            scamWhatHappens = "You receive a panic-inducing call: 'Your SBI/HDFC debit card is blocked due to incomplete KYC! Please share the 6-digit verification code sent to your phone immediately to unblock it.' In the background, the caller is attempting a net banking transfer or shopping transaction using your card.",
            scamWarningSigns = "• High pressure urgency: 'Your account will be suspended within 10 minutes!'\n• The caller asks you to read out an SMS that contains words like 'OTP', 'Transfer', or 'Do not share'.\n• Caller ID spoofing making the call appear from official bank numbers.",
            scamHowToStaySafe = "• Immediately hang up on anyone requesting an OTP, PIN, password, or CVV.\n• Call the official customer care number printed on the back of your physical debit card.\n• Keep SMS alerts active on your primary registered mobile number."
        ),
        EducationalArticle(
            id = "fraud_phishing_sms",
            title = "Phishing Links & Malicious APKs",
            subtitle = "Dangerous links disguised as electricity bills or parcel deliveries",
            iconEmoji = "🔗",
            keyTakeaways = listOf(
                "Never click on shortened links (bit.ly, tinyurl) sent via SMS or WhatsApp.",
                "Do not install '.apk' files downloaded from web browsers or chat apps.",
                "Utility companies never send personal mobile numbers for disconnection notices."
            ),
            content = "Phishing websites, malicious app packages, and account takeover prevention.",
            isFraudCard = true,
            scamWhatHappens = "You receive an SMS: 'Dear Customer, your electricity connection will be disconnected tonight at 9:30 PM due to unpaid bills. Download our update app or click here to update.' The link downloads a malicious APK or opens a fake payment portal that captures your card and banking credentials.",
            scamWarningSigns = "• Messages sent from regular 10-digit mobile numbers instead of official sender IDs (e.g., VM-BESCOM, AD-HDFCBK).\n• Grammatical errors and extreme urgency.\n• Requests to install remote access apps like AnyDesk, TeamViewer, or QuickSupport.",
            scamHowToStaySafe = "• Always verify bill dues directly on official government or provider portals.\n• Never install third-party unknown APKs outside the official Google Play Store.\n• If tricked, immediately call cyber crime helpline 1930 and freeze your bank cards."
        ),
        EducationalArticle(
            id = "fraud_fake_helpline",
            title = "Fake Customer Care Google Spoofing",
            subtitle = "Scammers listing fraudulent phone numbers on Google search",
            iconEmoji = "🔍",
            keyTakeaways = listOf(
                "Do not trust top Google search numbers for courier, airline, or food delivery support.",
                "Always access customer support through the verified in-app 'Help' section.",
                "Scammers often demand a ₹5 or ₹10 test recharge to initiate remote control."
            ),
            content = "Overview of search engine spoofing and customer support fraud.",
            isFraudCard = true,
            scamWhatHappens = "When facing an issue with an online order or wallet refund, users search Google for 'Zomato/Swiggy/Courier Customer Care'. Scammers manipulate search results with their own phone numbers. When called, they pose as helpful executives and instruct you to download a screen-sharing tool or pay a '₹5 verification fee' to steal credentials.",
            scamWarningSigns = "• The support agent asks you to download screen sharing apps (AnyDesk, RustDesk).\n• They ask you to initiate a payment on your UPI app to receive a refund.\n• The customer care number is a personal mobile number beginning with +91-9... or +91-8...",
            scamHowToStaySafe = "• Open the official app (e.g. Swiggy, Flipkart, Amazon) and use the internal Chat Support.\n• Banks and legitimate companies never resolve issues by having you download remote desktop apps.\n• Never share your screen while entering credentials or UPI PIN."
        ),
        EducationalArticle(
            id = "fraud_ponzi_telegram",
            title = "Fake Investment & 'Double Money' Schemes",
            subtitle = "Ponzi groups promising unrealistic daily profits on Telegram & WhatsApp",
            iconEmoji = "📉",
            keyTakeaways = listOf(
                "Guaranteed returns of 5%, 10%, or 50% per week do not exist legitimately.",
                "Scammers simulate fake account profits to convince victims to deposit larger amounts.",
                "Legitimate financial intermediaries are strictly registered with SEBI or RBI."
            ),
            content = "High-yield investment scams, crypto fraud, and task-based scams.",
            isFraudCard = true,
            scamWhatHappens = "Victims are added to Telegram/WhatsApp groups advertising 'Guaranteed Stock Tips', 'Crypto Arbitrage', or 'Work from home: Like YouTube videos for ₹50 per like'. Initially, scammers give small payouts (₹200 to ₹500) to build trust, then induce the user to invest ₹50,000+ into a fake portal. When the victim tries to withdraw, the scammers demand more 'taxes' and vanish.",
            scamWarningSigns = "• Claims of '100% Risk-Free Returns' and 'Double your money in 15 days'.\n• Unsolicited invites from anonymous administrators into investment groups.\n• Demands to send money to personal UPI IDs or dubious crypto wallet addresses.",
            scamHowToStaySafe = "• Always verify if an advisor or platform is SEBI-registered before investing.\n• If an investment proposition sounds too good to be true, it is guaranteed to be fraud.\n• Exit and report suspicious Telegram and WhatsApp groups immediately."
        ),
        EducationalArticle(
            id = "fraud_qr_scan",
            title = "QR Code Payment Scam",
            subtitle = "Fraudsters tricking sellers into scanning QR codes to 'receive' payment",
            iconEmoji = "📱",
            keyTakeaways = listOf(
                "Scanning a QR code always sends money out of your account.",
                "You NEVER scan a QR code to accept money as a seller.",
                "To receive payments, you only need to share your UPI ID or phone number."
            ),
            content = "QR code manipulation, marketplace fraud, and secure receipt practices.",
            isFraudCard = true,
            scamWhatHappens = "You list an old bicycle or textbook for sale on OLX or student forums. A buyer quickly agrees to the price without bargaining. They send an image of a QR code on WhatsApp saying: 'I have made the payment. Scan this QR code on Google Pay to credit the amount to your account.' Scanning the QR code prompts your UPI PIN and debits your bank!",
            scamWarningSigns = "• The buyer insists on paying via a QR code image sent via WhatsApp/chat.\n• The buyer is unusually eager and refuses to meet in person or use bank account transfer.\n• The UPI app shows a payment screen asking for your PIN with a 'Paying ₹X' heading.",
            scamHowToStaySafe = "• QR codes are for PAYING, not receiving. A buyer only needs your Phone number or UPI ID (VPA).\n• Never scan a QR code image from your phone gallery to receive funds.\n• Insist on in-person inspection and direct UPI verification for peer-to-peer sales."
        )
    )

    val quizQuestions = listOf(
        QuizQuestion(
            id = 1,
            topic = "Budgeting",
            question = "According to the popular 50/30/20 budgeting rule, what percentage of your income should ideally go towards 'Needs'?",
            options = listOf("20%", "30%", "50%", "70%"),
            correctIndex = 2,
            explanation = "Under the 50/30/20 rule: 50% is allocated for essential Needs (rent, food, utilities), 30% for Wants, and 20% for Savings and investments."
        ),
        QuizQuestion(
            id = 2,
            topic = "Digital Payment Safety",
            question = "When receiving money via UPI from someone, what must you do with your UPI PIN?",
            options = listOf(
                "Enter your UPI PIN to approve receipt",
                "Share your UPI PIN via SMS",
                "Never enter your UPI PIN to receive money",
                "Type the last two digits of your PIN"
            ),
            correctIndex = 2,
            explanation = "Your UPI PIN is required ONLY when money is being deducted from your account. You NEVER need to enter your PIN to receive money."
        ),
        QuizQuestion(
            id = 3,
            topic = "Emergency Fund",
            question = "What is the recommended size of an emergency fund for an individual or young professional?",
            options = listOf(
                "1 month of discretionary expenses",
                "3 to 6 months of essential living expenses",
                "10 years of total salary",
                "Equal to your credit card limit"
            ),
            correctIndex = 1,
            explanation = "A financial safety cushion of 3 to 6 months of essential living expenses protects you against sudden job loss, medical emergencies, or unexpected repairs without going into debt."
        ),
        QuizQuestion(
            id = 4,
            topic = "Credit Score",
            question = "What is generally considered an 'Excellent' CIBIL / credit score in India?",
            options = listOf(
                "300 to 500",
                "500 to 650",
                "750 to 900",
                "Above 1200"
            ),
            correctIndex = 2,
            explanation = "CIBIL scores range from 300 to 900. A score of 750 and above is considered excellent and entitles you to faster loan approvals and lower interest rates."
        ),
        QuizQuestion(
            id = 5,
            topic = "Investing Basics",
            question = "What does SIP stand for in personal finance and mutual fund investing?",
            options = listOf(
                "Safe Investment Policy",
                "Systematic Investment Plan",
                "Standard Income Portfolio",
                "Savings Insurance Premium"
            ),
            correctIndex = 1,
            explanation = "SIP stands for Systematic Investment Plan, which allows an investor to invest a fixed amount regularly (e.g. monthly) into a mutual fund scheme."
        ),
        QuizQuestion(
            id = 6,
            topic = "Loans & Interest",
            question = "Between a 'Flat Rate' of 10% and a 'Reducing Balance Rate' of 10% on a multi-year loan, which is cheaper?",
            options = listOf(
                "Flat Rate is cheaper",
                "Reducing Balance Rate is much cheaper",
                "Both cost the exact same amount",
                "Depends on your bank branch"
            ),
            correctIndex = 1,
            explanation = "Reducing balance interest charges interest only on the unpaid principal balance, whereas flat interest charges interest on the full initial loan amount throughout the tenure, making flat rates almost twice as expensive!"
        ),
        QuizQuestion(
            id = 7,
            topic = "Banking",
            question = "What is the primary difference between a Savings Account and a Current Account?",
            options = listOf(
                "Savings accounts are only for companies",
                "Current accounts are meant for business transactions and typically earn 0% interest",
                "Savings accounts have no daily withdrawal limits",
                "Current accounts provide guaranteed 12% returns"
            ),
            correctIndex = 1,
            explanation = "Savings accounts are designed for individuals to save and earn interest, while Current accounts are designed for businesses with unlimited daily transactions and typically offer zero interest."
        ),
        QuizQuestion(
            id = 8,
            topic = "Fraud Awareness",
            question = "A caller claims to be your bank manager and says your account will be blocked unless you share an OTP immediately. What should you do?",
            options = listOf(
                "Quickly read out the OTP to avoid account suspension",
                "Ask them to send the request via WhatsApp",
                "Hang up immediately; genuine banks never ask for OTPs over phone calls",
                "Give them your ATM PIN instead of the OTP"
            ),
            correctIndex = 2,
            explanation = "Bank representatives, RBI officials, and police will NEVER ask for your OTP, CVV, or passwords over phone calls. Any such request is 100% fraudulent."
        ),
        QuizQuestion(
            id = 9,
            topic = "Saving Habits",
            question = "What does the financial strategy 'Pay Yourself First' mean?",
            options = listOf(
                "Spend all your income on shopping before bills",
                "Deduct and transfer your savings target immediately when income arrives before spending",
                "Borrow money from friends to invest in stocks",
                "Pay cash bonuses to coworkers"
            ),
            correctIndex = 1,
            explanation = "'Pay Yourself First' means prioritizing your savings and investments the moment money arrives, ensuring your future goals are funded before lifestyle expenses consume your cash."
        ),
        QuizQuestion(
            id = 10,
            topic = "Fraud Awareness",
            question = "A buyer on OLX sends you a QR code on WhatsApp and asks you to scan it to 'receive' payment for your used book. What happens if you scan it?",
            options = listOf(
                "The money is automatically added to your bank account",
                "It takes you to your UPI app and debits money from your account if you enter your PIN",
                "It generates a free cashback coupon",
                "Nothing, QR codes only work in grocery stores"
            ),
            correctIndex = 1,
            explanation = "Scanning a QR code on UPI is ALWAYS an outgoing payment action. Fraudsters use this trick to initiate debits from unsuspecting sellers' accounts."
        )
    )
}
