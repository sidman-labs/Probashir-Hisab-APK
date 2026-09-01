package com.sidmansolution.probashirhisab

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sidmansolution.probashirhisab.data.AppRepository
import com.sidmansolution.probashirhisab.data.Txn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = AppRepository(app)

    val txns: StateFlow<List<Txn>> = repo.txns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val user = repo.user
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addTxn(type: String, amount: Double, label: String, sub: String?, note: String?, date: String) {
        viewModelScope.launch {
            repo.addTxn(
                Txn(
                    id = System.currentTimeMillis(),
                    type = type, amount = amount, label = label, sub = sub, note = note, date = date
                )
            )
        }
    }

    fun updateTxn(t: Txn) {
        viewModelScope.launch { repo.updateTxn(t) }
    }

    fun deleteTxn(id: Long) {
        viewModelScope.launch { repo.deleteTxn(id) }
    }

    fun clearTxns() {
        viewModelScope.launch { repo.clearTxns() }
    }

    fun saveUser(name: String, country: String, currency: String) {
        viewModelScope.launch { repo.saveUser(name, country, currency) }
    }
}
