package com.sanedge

import com.sanedge.config.DatabaseManager
import com.sanedge.config.DatabaseManagerImpl
import com.sanedge.repository.ISaldoRepository
import com.sanedge.repository.ITopupRepository
import com.sanedge.repository.ITransferRepository
import com.sanedge.repository.IUserRepository
import com.sanedge.repository.IWithdrawRepository
import com.sanedge.repository.SaldoRepository
import com.sanedge.repository.TopupRepository
import com.sanedge.repository.TransferRepository
import com.sanedge.repository.UserRepository
import com.sanedge.repository.WithdrawRepository
import com.sanedge.security.JwtProvider
import com.sanedge.service.AuthService
import com.sanedge.service.IAuthService
import com.sanedge.service.ISaldoService
import com.sanedge.service.ITopupService
import com.sanedge.service.ITransferService
import com.sanedge.service.IWithdrawService
import com.sanedge.service.SaldoService
import com.sanedge.service.TopupService
import com.sanedge.service.TransferService
import com.sanedge.service.WithdrawService
import com.sanedge.utilities.PasswordEncoder
import com.sanedge.utilities.PasswordEncoderImpl
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger



fun Application.configureKoin(){
    install(Koin){
        slf4jLogger()
        modules(
            module{
                single<DatabaseManager> { DatabaseManagerImpl() }
            },
            module{
                single<IUserRepository> { UserRepository(get()) }
                single<ISaldoRepository>{ SaldoRepository(get()) }
                single<ITopupRepository>{ TopupRepository(get()) }
                single<ITransferRepository>{ TransferRepository(get()) }
                single<IWithdrawRepository>{ WithdrawRepository(get()) }
                single<PasswordEncoder> { PasswordEncoderImpl()}
            },
            module{
                single<IAuthService> { AuthService(get (), get(), jwtConfig = JwtProvider) }
                single<ISaldoService> { SaldoService(get(), get()) }
                single<ITopupService> { TopupService(get(), get(), get()) }
                single<ITransferService> { TransferService(get(), get(), get()) }
                single<IWithdrawService> { WithdrawService(get(), get(), get()) }
            }
        )
    }
}