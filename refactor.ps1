# Refactor Script - Replace Spanish with English

# Model classes
(Get-ChildItem -Path "src" -Include *.java -Recurse) | ForEach-Object {
    $content = Get-Content $_.FullName -Raw -Encoding UTF8
    
    # Replace class names
    $content = $content -replace '\bUsuario\b', 'User'
    $content = $content -replace '\bBoleto\b', 'Ticket'
    $content = $content -replace '\bLugar\b', 'Place'
    $content = $content -replace '\bResena\b', 'Review'
    $content = $content -replace '\bCodigoTemporal\b', 'TemporaryCode'
    
    # Replace enums
    $content = $content -replace '\bEstadoBoleto\b', 'TicketStatus'
    $content = $content -replace '\bEstadoPago\b', 'PaymentStatus'
    $content = $content -replace '\bIdiomaTour\b', 'TourLanguage'
    $content = $content -replace '\bCategoriaLugar\b', 'PlaceCategory'
    $content = $content -replace '\bActividadesLugar\b', 'PlaceActivity'
    
    # Replace DAO classes
    $content = $content -replace '\bUsuarioDAO\b', 'UserDAO'
    $content = $content -replace '\bBoletoDAO\b', 'TicketDAO'
    $content = $content -replace '\bLugarDAO\b', 'PlaceDAO'
    $content = $content -replace '\bResenaDAO\b', 'ReviewDAO'
    $content = $content -replace '\bCodigoTemporalDAO\b', 'TemporaryCodeDAO'
    
    # Replace Service classes
    $content = $content -replace '\bUsuarioService\b', 'UserService'
    $content = $content -replace '\bBoletoService\b', 'TicketService'
    $content = $content -replace '\bLugarService\b', 'PlaceService'
    $content = $content -replace '\bResenaService\b', 'ReviewService'
    
    # Replace Controller classes (except ComprobanteController)
    $content = $content -replace '\bUsuarioRestAdminController\b', 'UserRestAdminController'
    $content = $content -replace '\bUsuarioRestAuthController\b', 'UserRestAuthController'
    $content = $content -replace '\bBoletoController\b', 'TicketController'
    $content = $content -replace '\bLugarRestController\b', 'PlaceRestController'
    $content = $content -replace '\bResenaController\b', 'ReviewController'
    
    # Replace common method names
    $content = $content -replace '\bguardarUsuario\b', 'saveUser'
    $content = $content -replace '\bobtenerUsuario\b', 'getUser'
    $content = $content -replace '\blistarUsuarios\b', 'listUsers'
    $content = $content -replace '\beliminarUsuario\b', 'deleteUser'
    $content = $content -replace '\bbuscarPorEmail\b', 'findByEmail'
    $content = $content -replace '\bexisteEmail\b', 'existsByEmail'
    
    $content = $content -replace '\bguardarBoleto\b', 'saveTicket'
    $content = $content -replace '\bobtenerBoleto\b', 'getTicket'
    $content = $content -replace '\blistarBoletos\b', 'listTickets'
    
    $content = $content -replace '\bguardarLugar\b', 'savePlace'
    $content = $content -replace '\bobtenerLugar\b', 'getPlace'
    $content = $content -replace '\blistarLugares\b', 'listPlaces'
    
    $content = $content -replace '\bguardarResena\b', 'saveReview'
    $content = $content -replace '\bobtenerResena\b', 'getReview'
    $content = $content -replace '\blistarResenas\b', 'listReviews'
    
    $content = $content -replace '\bcrearRol\b', 'createRole'
    $content = $content -replace '\bobtenerRol\b', 'getRole'
    $content = $content -replace '\blistarRoles\b', 'listRoles'
    
    # Replace common variables
    $content = $content -replace '\busuario\b', 'user'
    $content = $content -replace '\bboleto\b', 'ticket'
    $content = $content -replace '\blugar\b', 'place'
    $content = $content -replace '\bresena\b', 'review'
    $content = $content -replace '\bcodigo\b', 'code'
    $content = $content -replace '\bnombre\b', 'name'
    $content = $content -replace '\bdescripcion\b', 'description'
    $content = $content -replace '\bprecio\b', 'price'
    $content = $content -replace '\bfecha\b', 'date'
    $content = $content -replace '\bcantidad\b', 'quantity'
    $content = $content -replace '\bestado\b', 'status'
    
    # Replace field names
    $content = $content -replace '\bidUsuario\b', 'userId'
    $content = $content -replace '\bemailVerificado\b', 'emailVerified'
    $content = $content -replace '\bcodigoVerificacion\b', 'verificationCode'
    $content = $content -replace '\bexpiracionCodigo\b', 'codeExpiration'
    
    $content = $content -replace '\bid_Boleto\b', 'ticketId'
    $content = $content -replace '\bidLugar\b', 'placeId'
    $content = $content -replace '\bnombreLugar\b', 'placeName'
    $content = $content -replace '\bidiomaTour\b', 'tourLanguage'
    $content = $content -replace '\bcantidadAdultos\b', 'adultsQuantity'
    $content = $content -replace '\bcantidadNinos\b', 'childrenQuantity'
    $content = $content -replace '\bfechaBoleto\b', 'ticketDate'
    $content = $content -replace '\bestadoPago\b', 'paymentStatus'
    $content = $content -replace '\bfechaPago\b', 'paymentDate'
    $content = $content -replace '\bcodigoTransaccion\b', 'transactionCode'
    $content = $content -replace '\bestadoBoleto\b', 'ticketStatus'
    $content = $content -replace '\bfechaUso\b', 'usageDate'
    
    $content = $content -replace '\bid_lugar\b', 'placeId'
    $content = $content -replace '\bduracionTour\b', 'tourDuration'
    $content = $content -replace '\bimagenUrl\b', 'imageUrl'
    $content = $content -replace '\blinkDireccion\b', 'directionLink'
    $content = $content -replace '\bcontrolCupos\b', 'quotaControl'
    $content = $content -replace '\bstockAdulto\b', 'adultStock'
    $content = $content -replace '\bstockNino\b', 'childStock'
    $content = $content -replace '\bcategoriaLugar\b', 'placeCategory'
    $content = $content -replace '\bactividadesLugar\b', 'placeActivities'
    $content = $content -replace '\bidiomasTour\b', 'tourLanguages'
    $content = $content -replace '\bactividadesProgramadas\b', 'scheduledActivities'
    $content = $content -replace '\bnoAptoPara\b', 'notSuitableFor'
    
    $content = $content -replace '\bidResena\b', 'reviewId'
    $content = $content -replace '\bidBoleto\b', 'ticketId'
    $content = $content -replace '\bcalificacionGeneral\b', 'generalRating'
    $content = $content -replace '\batencion\b', 'attention'
    $content = $content -replace '\bexperiencia\b', 'experience'
    $content = $content -replace '\brecomendacion\b', 'recommendation'
    $content = $content -replace '\bcomentario\b', 'comment'
    $content = $content -replace '\bfechaCreacion\b', 'creationDate'
    
    # Save with UTF8 encoding
    Set-Content -Path $_.FullName -Value $content -Encoding UTF8 -NoNewline
}

Write-Host "Refactor completed successfully!" -ForegroundColor Green
