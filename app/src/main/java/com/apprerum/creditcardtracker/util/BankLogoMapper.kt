package com.apprerum.creditcardtracker.util

import com.apprerum.creditcardtracker.R

object BankLogoMapper {
    /**
     * Maps a bank name or card name to a drawable resource ID.
     * Prioritizes specific co-brand logos (keywords) over generic bank logos.
     */
    fun getBankLogo(name: String): Int {
        val lowerName = name.lowercase()
        
        return when {
            // --- Co-branded / Specific Brands ---
            lowerName.contains("amazon") -> R.drawable.ic_bank_default // Missing in repo
            lowerName.contains("flipkart") -> R.drawable.ic_bank_default // Missing in repo
            lowerName.contains("scapia") -> R.drawable.ic_bank_fdrl // Scapia is Federal Bank
            lowerName.contains("onecard") -> R.drawable.ic_bank_default // Metal card
            lowerName.contains("tata") || lowerName.contains("neu") -> R.drawable.ic_logo_tata
            lowerName.contains("swiggy") -> R.drawable.ic_logo_swiggy
            lowerName.contains("zomato") || lowerName.contains("blinkit") -> R.drawable.ic_logo_zomato
            lowerName.contains("ola") -> R.drawable.ic_bank_default
            lowerName.contains("uber") -> R.drawable.ic_logo_uber
            lowerName.contains("myntra") -> R.drawable.ic_bank_kkbk // Often Kotak co-brand
            lowerName.contains("indigo") -> R.drawable.ic_logo_indigo
            lowerName.contains("air india") -> R.drawable.ic_logo_airindia
            lowerName.contains("vistara") -> R.drawable.ic_logo_airindia // Merged/Related
            lowerName.contains("marriott") -> R.drawable.ic_logo_marriott
            lowerName.contains("irctc") -> R.drawable.ic_bank_sbin // Often SBI co-brand fallback
            lowerName.contains("bpcl") -> R.drawable.ic_bank_sbin // Often SBI
            lowerName.contains("hpcl") -> R.drawable.ic_bank_icic // Often ICICI
            lowerName.contains("indian oil") -> R.drawable.ic_bank_default
            lowerName.contains("samsung") -> R.drawable.ic_logo_samsung
            lowerName.contains("google pay") || lowerName.contains("gpay") -> R.drawable.ic_logo_googlepay
            lowerName.contains("paytm") -> R.drawable.ic_logo_paytm
            lowerName.contains("phonepe") -> R.drawable.ic_logo_phonpe
            lowerName.contains("cred") -> R.drawable.ic_bank_default
            lowerName.contains("jupiter") -> R.drawable.ic_bank_fdrl // Jupiter is Federal Bank
            lowerName.contains("slice") -> R.drawable.ic_bank_default
            lowerName.contains("uni") -> R.drawable.ic_bank_default
            lowerName.contains("fibe") -> R.drawable.ic_bank_default
            
            // --- Banks ---
            lowerName.contains("hdfc") -> R.drawable.ic_bank_hdfc
            lowerName.contains("sbi") || lowerName.contains("state bank") -> R.drawable.ic_bank_sbin
            lowerName.contains("icici") -> R.drawable.ic_bank_icic
            lowerName.contains("axis") -> R.drawable.ic_bank_utib
            lowerName.contains("kotak") -> R.drawable.ic_bank_kkbk
            lowerName.contains("indusind") -> R.drawable.ic_bank_indb
            lowerName.contains("rbl") || lowerName.contains("ratnakar") -> R.drawable.ic_bank_ratn
            lowerName.contains("yes") -> R.drawable.ic_bank_yesb
            lowerName.contains("idfc") -> R.drawable.ic_bank_idfb
            lowerName.contains("hsbc") -> R.drawable.ic_bank_default
            lowerName.contains("sc") || lowerName.contains("standard chartered") -> R.drawable.ic_bank_scbl
            lowerName.contains("amex") || lowerName.contains("american express") -> R.drawable.ic_logo_amex
            lowerName.contains("dbs") -> R.drawable.ic_bank_default
            lowerName.contains("bob") || lowerName.contains("baroda") -> R.drawable.ic_bank_barb
            lowerName.contains("union") -> R.drawable.ic_bank_ubin
            lowerName.contains("boi") || lowerName.contains("bank of india") -> R.drawable.ic_bank_bkid
            lowerName.contains("pnb") || lowerName.contains("punjab national") -> R.drawable.ic_bank_punb
            lowerName.contains("canara") -> R.drawable.ic_bank_cnrb
            lowerName.contains("indian bank") -> R.drawable.ic_bank_idib
            lowerName.contains("idbi") -> R.drawable.ic_bank_ibkl
            lowerName.contains("federal") -> R.drawable.ic_bank_fdrl
            lowerName.contains("south indian") -> R.drawable.ic_bank_sibl
            lowerName.contains("karur") || lowerName.contains("kvb") -> R.drawable.ic_bank_kvbl
            lowerName.contains("tamilnad") || lowerName.contains("tmb") -> R.drawable.ic_bank_tmbl
            lowerName.contains("city union") -> R.drawable.ic_bank_ciub
            lowerName.contains("csb") -> R.drawable.ic_bank_csbk
            lowerName.contains("dhanlaxmi") -> R.drawable.ic_bank_dlxb
            lowerName.contains("j&k") || lowerName.contains("jammu") -> R.drawable.ic_bank_jaka
            lowerName.contains("au small") || lowerName.contains("au bank") -> R.drawable.ic_bank_aubl
            lowerName.contains("ujjivan") -> R.drawable.ic_bank_ujvn
            
            else -> R.drawable.ic_bank_default
        }
    }
}
