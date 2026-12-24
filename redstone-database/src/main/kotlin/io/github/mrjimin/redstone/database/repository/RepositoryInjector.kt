package io.github.mrjimin.redstone.database.repository

import io.github.mrjimin.redstone.beans.BeanPostProcessor
import io.github.mrjimin.redstone.database.Transactions

internal class RepositoryInjector(private val transactions: Transactions) : BeanPostProcessor {
    override fun process(bean: Any) {
        if (bean is DatabaseRepository) bean.transactions = transactions
    }
}
