package com.example.data

object DefaultAcademyData {

    val basicConcepts: List<BasicConcept> = listOf(
        BasicConcept(
            id = "trading",
            title = "What is Trading?",
            tag = "Core Concept",
            plainEnglish = "Buying a financial asset at a lower price and selling it later at a higher price to earn a profit from price changes.",
            nseExample = "If you buy 500 Safaricom shares at KES 15.00 and later sell at KES 18.00, the KES 3.00 rise per share generates your gross gain before fees.",
            keyTakeaway = "Always include brokerage & statutory fees on both the buy and sell sides before counting profit.",
            iconType = BasicIconType.TRADING
        ),
        BasicConcept(
            id = "nse",
            title = "What is the NSE?",
            tag = "Kenya's Exchange",
            plainEnglish = "The Nairobi Securities Exchange (NSE) is Kenya's official, regulated marketplace where investors buy and sell shares of listed Kenyan companies.",
            nseExample = "Regulated by the Capital Markets Authority (CMA), trading runs Monday to Friday (typically 9:00 AM – 3:00 PM EAT, excluding public holidays).",
            keyTakeaway = "You do not buy directly from the NSE floor — you place orders through a CMA-licensed stockbroker or approved mobile platform.",
            iconType = BasicIconType.NSE_MARKET
        ),
        BasicConcept(
            id = "shares",
            title = "Stocks vs. Shares",
            tag = "Ownership",
            plainEnglish = "Both words refer to owning a small piece of a company. 'Stocks' usually refers to ownership in general, while 'shares' counts the exact units you hold.",
            nseExample = "Owning 1,000 shares of Equity Group (EQTY), KCB Group (KCB), or Safaricom (SCOM) makes you a part-owner of that business.",
            keyTakeaway = "As a shareholder, you can vote at Annual General Meetings (AGMs) and benefit when the company grows.",
            iconType = BasicIconType.SHARES
        ),
        BasicConcept(
            id = "dividends",
            title = "What are Dividends?",
            tag = "Cash Income",
            plainEnglish = "Your share of a company's profits paid out in cash (or occasionally extra shares) to shareholders who own the stock before the book closure date.",
            nseExample = "If a Kenyan bank declares a dividend of KES 2.00 per share and you hold 1,000 shares, your gross dividend is KES 2,000 (subject to withholding tax).",
            keyTakeaway = "For Kenyan resident individuals, dividend withholding tax is typically 5% — check the latest KRA rules for your investor status.",
            iconType = BasicIconType.DIVIDENDS
        )
    )

    val defaultLessons: List<VideoLesson> = listOf(
        VideoLesson(
            id = "nse-cds-basics",
            title = "How the NSE Works & Opening a CDS Account",
            description = "Learn how the Nairobi Securities Exchange operates, how to open a CDS account via CMA-licensed brokers or M-Pesa/Ziidi Trader, and what T+3 settlement means.",
            youtubeVideoId = "p7HKvqRI_Bo",
            durationLabel = "06:45",
            category = "Getting Started",
            keyTakeaways = listOf(
                "A CDS (Central Depository System) account holds your NSE shares electronically in your name.",
                "Always use a CMA-licensed stockbroker or approved digital channel such as M-Pesa / Ziidi Trader.",
                "NSE equity trades settle on a T+3 basis — three business days after the trade date."
            ),
            checkpoints = listOf(
                QuizCheckpoint(
                    id = "cp-1a",
                    timestampSeconds = 20,
                    question = "What account must every investor open before buying or selling shares on the NSE?",
                    options = listOf(
                        "A Central Depository System (CDS) account",
                        "A Foreign Exchange Margin account",
                        "A KRA Corporate Payroll account",
                        "A Cryptocurrency Wallet"
                    ),
                    correctIndex = 0,
                    explanation = "A CDS account (managed through CDSC and opened via a CMA-licensed broker) electronically holds your NSE shares."
                ),
                QuizCheckpoint(
                    id = "cp-1b",
                    timestampSeconds = 45,
                    question = "If you sell shares on Monday (with no public holidays), when does T+3 settlement complete?",
                    options = listOf(
                        "Immediately within 5 minutes",
                        "Tuesday (next business day)",
                        "Thursday (3 business days later)",
                        "The following Monday"
                    ),
                    correctIndex = 2,
                    explanation = "T+3 means Trade Date (Monday) plus 3 business days: Tuesday (T+1), Wednesday (T+2), Thursday (T+3)."
                )
            ),
            isDefault = true
        ),
        VideoLesson(
            id = "market-vs-limit-orders",
            title = "Market Orders vs. Limit Orders",
            description = "Master the two core order types used on the NSE so you never accidentally overpay or sell shares below your target price.",
            youtubeVideoId = "Xn7KWR9EOGQ",
            durationLabel = "05:30",
            category = "Order Execution",
            keyTakeaways = listOf(
                "A Market Order executes immediately at the best available price in the order book.",
                "A Limit Order lets you set the exact maximum price you will buy at, or minimum price you will sell at.",
                "Limit orders protect beginners when NSE share liquidity is thin or bid-ask spreads are wide."
            ),
            checkpoints = listOf(
                QuizCheckpoint(
                    id = "cp-2a",
                    timestampSeconds = 18,
                    question = "You want to buy SCOM shares ONLY if the price drops to KES 16.00 or lower. Which order should you place?",
                    options = listOf(
                        "A Market Order",
                        "A Limit Buy Order at KES 16.00",
                        "A Margin Call Order",
                        "A Book Closure Order"
                    ),
                    correctIndex = 1,
                    explanation = "A Limit Buy Order sets a price ceiling — your order only fills at KES 16.00 or better."
                ),
                QuizCheckpoint(
                    id = "cp-2b",
                    timestampSeconds = 40,
                    question = "What is the main risk of placing a Market Order on a thinly traded stock?",
                    options = listOf(
                        "Your shares cannot receive dividends",
                        "You might fill at a worse price than expected",
                        "Your CDS account gets suspended",
                        "Fees drop to zero"
                    ),
                    correctIndex = 1,
                    explanation = "Because Market Orders prioritize speed over price, wide bid-ask spreads can result in paying more or receiving less."
                )
            ),
            isDefault = true
        ),
        VideoLesson(
            id = "profit-loss-nse-fees",
            title = "How to Calculate Profit, Loss & NSE Fees",
            description = "Break down NSE brokerage commissions, CMA/NSE/CDSC statutory levies (~2.10% per side), round-trip impact, and your exact break-even sell price.",
            youtubeVideoId = "F3QpgXBtDeo",
            durationLabel = "07:15",
            category = "Math & Fees",
            keyTakeaways = listOf(
                "NSE equity trades typically carry ~2.10% total fee per side (~4.20% round-trip) covering brokerage and statutory levies.",
                "Your Net Profit = (Gross Sell Proceeds − Sell Fees) + Dividends − (Gross Buy Cost + Buy Fees).",
                "Because fees hit both buy and sell, the stock must climb roughly ~4.3%+ just to break even without dividends."
            ),
            checkpoints = listOf(
                QuizCheckpoint(
                    id = "cp-3a",
                    timestampSeconds = 22,
                    question = "Why is your break-even sell price higher than your buy price on the NSE?",
                    options = listOf(
                        "Shares expire after 30 days",
                        "Fees apply on both buying and selling (round-trip cost)",
                        "Dividends subtract from your share count",
                        "CDSC charges a daily storage penalty"
                    ),
                    correctIndex = 1,
                    explanation = "You pay brokerage and statutory levies when you enter AND again when you exit, creating a round-trip hurdle."
                ),
                QuizCheckpoint(
                    id = "cp-3b",
                    timestampSeconds = 48,
                    question = "Using the ~2.10% fee per side estimate, what is the approximate round-trip fee rate?",
                    options = listOf(
                        "0.21%",
                        "1.05%",
                        "4.20%",
                        "15.00%"
                    ),
                    correctIndex = 2,
                    explanation = "2.10% on entry plus ~2.10% on exit equals roughly 4.20% round-trip (verify exact tiers with your broker)."
                )
            ),
            isDefault = true
        ),
        VideoLesson(
            id = "dividends-cgt-risk",
            title = "Dividends, Capital Gains & Risk Management",
            description = "Understand dividend payouts, why capital gains on listed NSE shares are CGT-exempt in Kenya, and simple position-sizing habits for beginners.",
            youtubeVideoId = "WEDIj9JBTC8",
            durationLabel = "06:20",
            category = "Long-Term Habits",
            keyTakeaways = listOf(
                "Capital gains on shares listed and traded on the NSE are generally exempt from Capital Gains Tax (CGT) in Kenya.",
                "Dividends provide cash flow independent of short-term share price swings, typically subject to withholding tax.",
                "Never put all your savings into one stock — diversify across sectors and only invest money you won't need soon."
            ),
            checkpoints = listOf(
                QuizCheckpoint(
                    id = "cp-4a",
                    timestampSeconds = 20,
                    question = "In Kenya, how are capital gains on shares listed and traded on the NSE generally treated for CGT?",
                    options = listOf(
                        "Taxed at 30% flat",
                        "Exempt from Capital Gains Tax (CGT)",
                        "Double-taxed by CMA",
                        "Only allowed for foreign investors"
                    ),
                    correctIndex = 1,
                    explanation = "Under Kenyan tax law, gains from selling listed shares on the NSE are exempt from Capital Gains Tax (always verify current Finance Act updates)."
                ),
                QuizCheckpoint(
                    id = "cp-4b",
                    timestampSeconds = 44,
                    question = "Which habit best protects a beginner stock market investor?",
                    options = listOf(
                        "Borrowing short-term loans to chase hot tips",
                        "Putting 100% of savings into one share",
                        "Diversifying across strong sectors & risking only what you can afford to hold",
                        "Trading every 10 minutes without checking fees"
                    ),
                    correctIndex = 2,
                    explanation = "Diversification, patience, and investing surplus funds reduce the emotional and financial impact of normal market dips."
                )
            ),
            isDefault = true
        )
    )

    val glossaryTerms: List<GlossaryTerm> = listOf(
        GlossaryTerm(
            id = "g-nse",
            term = "NSE",
            category = "Market",
            shortDefinition = "Nairobi Securities Exchange — Kenya's official regulated stock exchange where public companies list shares, bonds, and ETFs for investors to trade.",
            nseExample = "Safaricom (SCOM), Equity Group (EQTY), KCB Group (KCB), and EABL are listed on the NSE."
        ),
        GlossaryTerm(
            id = "g-cds",
            term = "CDS Account",
            category = "Accounts",
            shortDefinition = "Central Depository System account that holds your shares electronically in your name, similar to a bank account for stocks instead of cash.",
            nseExample = "You open a CDS account through a CMA-licensed stockbroker or approved mobile platform before buying NSE shares."
        ),
        GlossaryTerm(
            id = "g-share",
            term = "Share / Stock",
            category = "Market",
            shortDefinition = "A unit of ownership in a listed company. Buying shares makes you a part-owner entitled to potential price growth and dividends.",
            nseExample = "If you buy 500 shares of KCB Group, you own 500 units of KCB's equity."
        ),
        GlossaryTerm(
            id = "g-dividend",
            term = "Dividend",
            category = "Returns",
            shortDefinition = "A portion of a company's profits distributed in cash to shareholders who hold the stock before its announced book closure date.",
            nseExample = "A KES 1.50 dividend per share pays KES 1,500 gross if you own 1,000 shares."
        ),
        GlossaryTerm(
            id = "g-limit",
            term = "Limit Order",
            category = "Trading",
            shortDefinition = "An instruction to buy only at or below your chosen price, or sell only at or above your chosen price. Protects you from surprise fills.",
            nseExample = "Placing a Limit Buy for EQTY at KES 42.00 ensures you will never pay KES 43.00."
        ),
        GlossaryTerm(
            id = "g-market",
            term = "Market Order",
            category = "Trading",
            shortDefinition = "An instruction to buy or sell immediately at the best available price currently offered in the NSE order book.",
            nseExample = "Fast execution, but be cautious if the gap between buy and sell prices is wide."
        ),
        GlossaryTerm(
            id = "g-t3",
            term = "T+3 Settlement",
            category = "Trading",
            shortDefinition = "The standard NSE timeline where cash and share ownership officially finalize three business days after the trade date (T).",
            nseExample = "If you sell shares on Tuesday, expect your settled cash by Friday (excluding weekends and holidays)."
        ),
        GlossaryTerm(
            id = "g-cgt",
            term = "Capital Gain",
            category = "Returns",
            shortDefinition = "The profit made when you sell shares for more than you paid to buy them. Listed NSE shares are generally CGT-exempt in Kenya.",
            nseExample = "Buying at KES 10 and selling at KES 14 creates a KES 4 per share gross capital gain."
        ),
        GlossaryTerm(
            id = "g-fee",
            term = "Brokerage Fee",
            category = "Fees & Tax",
            shortDefinition = "Commission paid to your stockbroker plus statutory levies (CMA, NSE, CDSC, Investor Compensation Fund) when buying or selling shares.",
            nseExample = "Combined costs typically average ~2.10% per side (~4.20% round-trip) on smaller retail orders."
        ),
        GlossaryTerm(
            id = "g-cma",
            term = "CMA",
            category = "Accounts",
            shortDefinition = "Capital Markets Authority — Kenya's government regulator responsible for licensing brokers and protecting investors on the NSE.",
            nseExample = "Always confirm your broker appears on the official CMA list of licensed stockbrokers."
        ),
        GlossaryTerm(
            id = "g-spread",
            term = "Bid-Ask Spread",
            category = "Trading",
            shortDefinition = "The difference between the highest price a buyer offers (Bid) and the lowest price a seller asks (Ask) in the market.",
            nseExample = "If Bid is KES 16.40 and Ask is KES 16.60, the spread is KES 0.20."
        ),
        GlossaryTerm(
            id = "g-bluechip",
            term = "Blue-Chip Stock",
            category = "Market",
            shortDefinition = "A large, well-established, financially strong company with a long history of steady earnings and reliable market activity.",
            nseExample = "Beginners often study major banks, telecoms, and manufacturers as examples of blue-chip stocks."
        )
    )

    val glossaryCategories = listOf("All", "Market", "Accounts", "Trading", "Returns", "Fees & Tax")

    val defaultCalculatorPresets: List<CalculatorPreset> = listOf(
        CalculatorPreset(
            id = "preset-scom",
            label = "SCOM Example",
            buyPrice = "16.50",
            sellPrice = "19.80",
            shares = "1000",
            dividends = "600"
        ),
        CalculatorPreset(
            id = "preset-eqty",
            label = "EQTY Bank",
            buyPrice = "42.00",
            sellPrice = "48.50",
            shares = "500",
            dividends = "2000"
        ),
        CalculatorPreset(
            id = "preset-kcb",
            label = "KCB Dip Test",
            buyPrice = "36.00",
            sellPrice = "34.50",
            shares = "800",
            dividends = "0"
        )
    )
}
