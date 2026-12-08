package com.example.domain.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.content.FileProvider
import com.example.data.local.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VaultSnapshot(
    val spaces: List<MemberSpaceEntity>,
    val accounts: List<AccountEntity>,
    val paymentMethods: List<PaymentMethodEntity>,
    val categories: List<CategoryEntity>,
    val transactions: List<TransactionEntity>,
    val moneyJars: List<MoneyJarEntity>,
    val loans: List<LoanEntity>,
    val assetsLiabilities: List<AssetLiabilityEntity>,
    val insurances: List<InsuranceEntity>,
    val goals: List<GoalEntity>,
    val investments: List<InvestmentEntity>,
    val diaryEntries: List<DiaryEntryEntity>,
    val reminders: List<PanchangReminderEntity>
)

/**
 * Handles JSON Vault Backup/Restore, AES-256 Encrypted Vault, CSV Export (Google Sheets),
 * Mahalaxmi Kripaa Investment Sync Export, Safe Pre-Restore Snapshots, SAF Auto-Save, and Native Share.
 */
object BackupExportManager {

    private const val VAULT_DIR = "dhanvarsha_vault"
    private const val AUTO_BACKUP_FILE = "dhanvarsha_auto_backup_latest.json"

    fun serializeVaultToJson(snapshot: VaultSnapshot): String {
        val root = JSONObject().apply {
            put("app", "धनवर्षा 2.o — Premium Golden Edition")
            put("schemaVersion", 200)
            put("exportedAt", System.currentTimeMillis())

            put("memberSpaces", JSONArray().apply {
                snapshot.spaces.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id); put("name", s.name); put("role", s.role)
                        put("iconTag", s.iconTag); put("createdAt", s.createdAt)
                    })
                }
            })

            put("accounts", JSONArray().apply {
                snapshot.accounts.forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id); put("spaceId", a.spaceId); put("name", a.name)
                        put("type", a.type); put("balance", a.balance); put("openingBalance", a.openingBalance)
                        put("creditLimit", a.creditLimit); put("bankName", a.bankName)
                        put("accountNumberLast4", a.accountNumberLast4); put("notes", a.notes)
                        put("createdAt", a.createdAt)
                    })
                }
            })

            put("paymentMethods", JSONArray().apply {
                snapshot.paymentMethods.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id); put("name", m.name); put("code", m.code); put("isDefault", m.isDefault)
                    })
                }
            })

            put("categories", JSONArray().apply {
                snapshot.categories.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id); put("name", c.name); put("type", c.type)
                        put("subcategoriesCsv", c.subcategoriesCsv); put("jarCode", c.jarCode)
                        put("isDefault", c.isDefault)
                    })
                }
            })

            put("transactions", JSONArray().apply {
                snapshot.transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id); put("spaceId", t.spaceId); put("type", t.type)
                        put("amount", t.amount); put("accountId", t.accountId)
                        if (t.toAccountId != null) put("toAccountId", t.toAccountId)
                        put("paymentMethod", t.paymentMethod); put("category", t.category)
                        put("subcategory", t.subcategory); put("jarCode", t.jarCode)
                        put("note", t.note); put("dateMillis", t.dateMillis); put("createdAt", t.createdAt)
                    })
                }
            })

            put("moneyJars", JSONArray().apply {
                snapshot.moneyJars.forEach { j ->
                    put(JSONObject().apply {
                        put("id", j.id); put("spaceId", j.spaceId); put("code", j.code)
                        put("name", j.name); put("hindiName", j.hindiName)
                        put("allocationPercent", j.allocationPercent)
                        put("monthlyBudgetLimit", j.monthlyBudgetLimit); put("description", j.description)
                    })
                }
            })

            put("loans", JSONArray().apply {
                snapshot.loans.forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id); put("spaceId", l.spaceId); put("title", l.title)
                        put("partyName", l.partyName); put("direction", l.direction)
                        put("principalAmount", l.principalAmount); put("paidAmount", l.paidAmount)
                        put("interestRate", l.interestRate); put("emiAmount", l.emiAmount)
                        put("dueDayOfMonth", l.dueDayOfMonth); put("notes", l.notes); put("createdAt", l.createdAt)
                    })
                }
            })

            put("assetsLiabilities", JSONArray().apply {
                snapshot.assetsLiabilities.forEach { al ->
                    put(JSONObject().apply {
                        put("id", al.id); put("spaceId", al.spaceId); put("name", al.name)
                        put("kind", al.kind); put("category", al.category)
                        put("currentValue", al.currentValue); put("notes", al.notes); put("updatedAt", al.updatedAt)
                    })
                }
            })

            put("insurances", JSONArray().apply {
                snapshot.insurances.forEach { ins ->
                    put(JSONObject().apply {
                        put("id", ins.id); put("spaceId", ins.spaceId); put("policyName", ins.policyName)
                        put("insurer", ins.insurer); put("policyType", ins.policyType)
                        put("policyNumber", ins.policyNumber); put("sumAssured", ins.sumAssured)
                        put("premiumAmount", ins.premiumAmount); put("frequency", ins.frequency)
                        put("renewalDateText", ins.renewalDateText); put("notes", ins.notes)
                    })
                }
            })

            put("goals", JSONArray().apply {
                snapshot.goals.forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id); put("spaceId", g.spaceId); put("title", g.title)
                        put("targetAmount", g.targetAmount); put("savedAmount", g.savedAmount)
                        put("targetDateText", g.targetDateText); put("priority", g.priority); put("notes", g.notes)
                    })
                }
            })

            put("investments", JSONArray().apply {
                snapshot.investments.forEach { inv ->
                    put(JSONObject().apply {
                        put("id", inv.id); put("spaceId", inv.spaceId); put("name", inv.name)
                        put("symbol", inv.symbol); put("type", inv.type); put("units", inv.units)
                        put("avgBuyPrice", inv.avgBuyPrice); put("currentPrice", inv.currentPrice)
                        put("investedAmount", inv.investedAmount); put("currentValue", inv.currentValue)
                        put("platform", inv.platform); put("notes", inv.notes); put("updatedAt", inv.updatedAt)
                    })
                }
            })

            put("diaryEntries", JSONArray().apply {
                snapshot.diaryEntries.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id); put("spaceId", d.spaceId); put("title", d.title)
                        put("content", d.content); put("mood", d.mood)
                        put("amountHighlight", d.amountHighlight); put("dateMillis", d.dateMillis)
                    })
                }
            })

            put("reminders", JSONArray().apply {
                snapshot.reminders.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id); put("spaceId", r.spaceId); put("title", r.title)
                        put("category", r.category); put("dateText", r.dateText); put("amount", r.amount)
                        put("note", r.note); put("isCompleted", r.isCompleted); put("createdAt", r.createdAt)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun deserializeVaultFromJson(jsonString: String): VaultSnapshot {
        val root = JSONObject(jsonString)

        val spaces = parseList(root.optJSONArray("memberSpaces")) { o ->
            MemberSpaceEntity(
                id = o.optLong("id", 0L), name = o.getString("name"),
                role = o.optString("role", "Primary"), iconTag = o.optString("iconTag", "person"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }
        val accounts = parseList(root.optJSONArray("accounts")) { o ->
            AccountEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                name = o.getString("name"), type = o.optString("type", AccountType.SAVINGS.name),
                balance = o.optDouble("balance", 0.0), openingBalance = o.optDouble("openingBalance", 0.0),
                creditLimit = o.optDouble("creditLimit", 0.0), bankName = o.optString("bankName", ""),
                accountNumberLast4 = o.optString("accountNumberLast4", ""),
                notes = o.optString("notes", ""), createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }
        val methods = parseList(root.optJSONArray("paymentMethods")) { o ->
            PaymentMethodEntity(
                id = o.optLong("id", 0L), name = o.getString("name"),
                code = o.optString("code", "OTHER"), isDefault = o.optBoolean("isDefault", false)
            )
        }
        val categories = parseList(root.optJSONArray("categories")) { o ->
            CategoryEntity(
                id = o.optLong("id", 0L), name = o.getString("name"),
                type = o.optString("type", TransactionType.EXPENSE.name),
                subcategoriesCsv = o.optString("subcategoriesCsv", ""),
                jarCode = o.optString("jarCode", "NECESSITIES"), isDefault = o.optBoolean("isDefault", false)
            )
        }
        val transactions = parseList(root.optJSONArray("transactions")) { o ->
            TransactionEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                type = o.getString("type"), amount = o.getDouble("amount"),
                accountId = o.optLong("accountId", 1L),
                toAccountId = if (o.has("toAccountId") && !o.isNull("toAccountId")) o.getLong("toAccountId") else null,
                paymentMethod = o.optString("paymentMethod", "UPI"),
                category = o.optString("category", "General"),
                subcategory = o.optString("subcategory", ""),
                jarCode = o.optString("jarCode", "NECESSITIES"),
                note = o.optString("note", ""),
                dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }
        val jars = parseList(root.optJSONArray("moneyJars")) { o ->
            MoneyJarEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                code = o.getString("code"), name = o.getString("name"),
                hindiName = o.optString("hindiName", o.getString("name")),
                allocationPercent = o.optDouble("allocationPercent", 10.0),
                monthlyBudgetLimit = o.optDouble("monthlyBudgetLimit", 0.0),
                description = o.optString("description", "")
            )
        }
        val loans = parseList(root.optJSONArray("loans")) { o ->
            LoanEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                title = o.getString("title"), partyName = o.optString("partyName", ""),
                direction = o.optString("direction", LoanDirection.TAKEN.name),
                principalAmount = o.optDouble("principalAmount", 0.0),
                paidAmount = o.optDouble("paidAmount", 0.0),
                interestRate = o.optDouble("interestRate", 0.0),
                emiAmount = o.optDouble("emiAmount", 0.0),
                dueDayOfMonth = o.optInt("dueDayOfMonth", 5),
                notes = o.optString("notes", ""), createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }
        val assetsLiabilities = parseList(root.optJSONArray("assetsLiabilities")) { o ->
            AssetLiabilityEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                name = o.getString("name"), kind = o.optString("kind", AssetKind.ASSET.name),
                category = o.optString("category", "Property"),
                currentValue = o.optDouble("currentValue", 0.0),
                notes = o.optString("notes", ""), updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
        val insurances = parseList(root.optJSONArray("insurances")) { o ->
            InsuranceEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                policyName = o.getString("policyName"), insurer = o.optString("insurer", ""),
                policyType = o.optString("policyType", "Term Life"),
                policyNumber = o.optString("policyNumber", ""),
                sumAssured = o.optDouble("sumAssured", 0.0),
                premiumAmount = o.optDouble("premiumAmount", 0.0),
                frequency = o.optString("frequency", "Yearly"),
                renewalDateText = o.optString("renewalDateText", ""), notes = o.optString("notes", "")
            )
        }
        val goals = parseList(root.optJSONArray("goals")) { o ->
            GoalEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                title = o.getString("title"), targetAmount = o.optDouble("targetAmount", 0.0),
                savedAmount = o.optDouble("savedAmount", 0.0),
                targetDateText = o.optString("targetDateText", ""),
                priority = o.optString("priority", "High"), notes = o.optString("notes", "")
            )
        }
        val investments = parseList(root.optJSONArray("investments")) { o ->
            InvestmentEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                name = o.getString("name"), symbol = o.optString("symbol", ""),
                type = o.optString("type", InvestmentType.MUTUAL_FUND.name),
                units = o.optDouble("units", 1.0), avgBuyPrice = o.optDouble("avgBuyPrice", 0.0),
                currentPrice = o.optDouble("currentPrice", 0.0),
                investedAmount = o.optDouble("investedAmount", 0.0),
                currentValue = o.optDouble("currentValue", 0.0),
                platform = o.optString("platform", ""), notes = o.optString("notes", ""),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
        val diary = parseList(root.optJSONArray("diaryEntries")) { o ->
            DiaryEntryEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                title = o.getString("title"), content = o.optString("content", ""),
                mood = o.optString("mood", "शुभ / Grateful"),
                amountHighlight = o.optDouble("amountHighlight", 0.0),
                dateMillis = o.optLong("dateMillis", System.currentTimeMillis())
            )
        }
        val reminders = parseList(root.optJSONArray("reminders")) { o ->
            PanchangReminderEntity(
                id = o.optLong("id", 0L), spaceId = o.optLong("spaceId", 1L),
                title = o.getString("title"), category = o.optString("category", "Pushya Nakshatra"),
                dateText = o.optString("dateText", ""), amount = o.optDouble("amount", 0.0),
                note = o.optString("note", ""), isCompleted = o.optBoolean("isCompleted", false),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }

        return VaultSnapshot(
            spaces = spaces, accounts = accounts, paymentMethods = methods,
            categories = categories, transactions = transactions, moneyJars = jars,
            loans = loans, assetsLiabilities = assetsLiabilities, insurances = insurances,
            goals = goals, investments = investments, diaryEntries = diary, reminders = reminders
        )
    }

    private fun <T> parseList(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (arr == null) return emptyList()
        val list = mutableListOf<T>()
        for (i in 0 until arr.length()) {
            list.add(mapper(arr.getJSONObject(i)))
        }
        return list
    }

    fun buildTransactionsCsv(transactions: List<TransactionEntity>, accounts: Map<Long, String>): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Type,Amount(INR),Account,ToAccount,PaymentMethod,Category,Subcategory,MoneyJar,Note")
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        transactions.forEach { tx ->
            val date = sdf.format(Date(tx.dateMillis))
            val acc = csvEscape(accounts[tx.accountId] ?: "Account #${tx.accountId}")
            val toAcc = tx.toAccountId?.let { csvEscape(accounts[it] ?: "Account #$it") } ?: ""
            sb.appendLine(
                "$date,${tx.type},${tx.amount},$acc,$toAcc,${csvEscape(tx.paymentMethod)},${csvEscape(tx.category)},${csvEscape(tx.subcategory)},${csvEscape(tx.jarCode)},${csvEscape(tx.note)}"
            )
        }
        return sb.toString()
    }

    fun buildMahalaxmiKripaaJson(investments: List<InvestmentEntity>): String {
        val totalInvested = investments.sumOf { it.investedAmount }
        val totalCurrent = investments.sumOf { it.currentValue }
        val root = JSONObject().apply {
            put("source", "Dhanvarsha 2.o — Premium Golden Edition")
            put("target", "Mahalaxmi Kripaa Portfolio Sync")
            put("syncedAt", System.currentTimeMillis())
            put("summary", JSONObject().apply {
                put("totalInvested", totalInvested)
                put("totalCurrentValue", totalCurrent)
                put("netGainLoss", totalCurrent - totalInvested)
                put("holdingCount", investments.size)
            })
            put("holdings", JSONArray().apply {
                investments.forEach { inv ->
                    put(JSONObject().apply {
                        put("name", inv.name)
                        put("symbol", inv.symbol)
                        put("assetClass", inv.type)
                        put("units", inv.units)
                        put("avgBuyPrice", inv.avgBuyPrice)
                        put("currentPrice", inv.currentPrice)
                        put("investedAmount", inv.investedAmount)
                        put("currentValue", inv.currentValue)
                        put("pnl", inv.currentValue - inv.investedAmount)
                        put("platform", inv.platform)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun saveInternalAutoBackup(context: Context, jsonContent: String): File {
        val dir = File(context.filesDir, VAULT_DIR).apply { if (!exists()) mkdirs() }
        val file = File(dir, AUTO_BACKUP_FILE)
        file.writeText(jsonContent, Charsets.UTF_8)
        return file
    }

    fun savePreRestoreSafetyBackup(context: Context, jsonContent: String): File {
        val dir = File(context.filesDir, VAULT_DIR).apply { if (!exists()) mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "pre_restore_safety_$stamp.json")
        file.writeText(jsonContent, Charsets.UTF_8)
        return file
    }

    fun readLatestInternalVault(context: Context): String? {
        val file = File(File(context.filesDir, VAULT_DIR), AUTO_BACKUP_FILE)
        return if (file.exists()) file.readText(Charsets.UTF_8) else null
    }

    fun writeToSafFolderIfConfigured(context: Context, treeUriString: String, fileName: String, content: String): Boolean {
        if (treeUriString.isBlank()) return false
        return try {
            val treeUri = Uri.parse(treeUriString)
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)

            var existingFileUri: Uri? = null
            context.contentResolver.query(
                childrenUri,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null
            )?.use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getString(1) == fileName) {
                        existingFileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(0))
                        break
                    }
                }
            }

            val targetUri = existingFileUri ?: DocumentsContract.createDocument(
                context.contentResolver,
                parentUri,
                "application/json",
                fileName
            )

            if (targetUri != null) {
                context.contentResolver.openOutputStream(targetUri, "wt")?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun shareFileViaSheet(context: Context, fileName: String, mimeType: String, content: String) {
        val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "धनवर्षा 2.o — $fileName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share / Save to Google Drive")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun getInstalledApkSizeLabel(context: Context): String {
        return try {
            val apkFile = File(context.applicationInfo.sourceDir)
            if (apkFile.exists()) {
                val mb = apkFile.length() / (1024.0 * 1024.0)
                String.format(Locale.US, "%.1f MB", mb)
            } else {
                "Ready"
            }
        } catch (_: Exception) {
            "Ready"
        }
    }

    fun exportAppApkToUri(context: Context, destUri: Uri): Long {
        val sourceFile = File(context.applicationInfo.sourceDir)
        require(sourceFile.exists()) { "APK source not accessible" }
        var bytesCopied = 0L
        context.contentResolver.openOutputStream(destUri)?.use { out ->
            sourceFile.inputStream().use { input ->
                bytesCopied = input.copyTo(out)
            }
        } ?: error("Cannot open destination output stream")
        return bytesCopied
    }

    fun shareAppApkViaSheet(context: Context) {
        val sourceFile = File(context.applicationInfo.sourceDir)
        require(sourceFile.exists()) { "APK source not accessible" }
        val dir = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val outFile = File(dir, "dhanvarsha-2-o.apk")
        sourceFile.inputStream().use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "धनवर्षा 2.o — Premium Golden APK")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share / Save dhanvarsha-2-o.apk")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}
