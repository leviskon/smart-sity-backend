    package ru.smart.common.domain.dataproviders.postgres.entities

    import org.springframework.data.domain.AfterDomainEventPublication
    import org.springframework.data.domain.DomainEvents
    import ru.smart.common.domain.dataproviders.postgres.entities.interfaces.DomainEvent
    import ru.smart.common.domain.dataproviders.postgres.entities.interfaces.SoftDeleteEntity
    import java.io.Serializable
    import javax.persistence.MappedSuperclass

    @MappedSuperclass
    abstract class AggregateRoot<ID: Serializable>(
        id: ID
    ) : DomainEntity<ID>(id), SoftDeleteEntity {

        @field:Transient
        private val _domainEvents: MutableList<DomainEvent> = mutableListOf()

        protected fun registerEvent(event: DomainEvent) {
            _domainEvents.add(event)
        }

        @AfterDomainEventPublication
        protected fun clearDomainEvents() {
            _domainEvents.clear()
        }

        @DomainEvents
        protected fun domainEvents(): Collection<DomainEvent> {
            return _domainEvents.toList()
        }
    }