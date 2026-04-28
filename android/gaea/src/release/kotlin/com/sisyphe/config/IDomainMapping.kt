package com.sisyphe.config

interface IDomainMapping {

    fun filterDomainMapper(domainMapping: DomainMapping): DomainMapping
}