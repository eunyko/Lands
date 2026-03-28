#!/bin/bash

# Diretórios onde os servidores estão localizados
directories=(
  "aquatic"
  "auth"
  "bungee"
  "duels"
  "pvp"
  "builds"
)

# Diretórios de hubs
hubs=(
  "hubs/main"
  "hubs/duels"
  "hubs/pvp"
  "hubs/aquatic"
  "hubs/bedwars"
)

# Diretórios de servidores Bedwars
bedwars_servers=(
  "bedwars-list/server-1"
)

# Função para iniciar servidores a partir de uma lista de diretórios
start_servers() {
  for dir in "$@"; do
    cd "$dir" && ./start.sh
    # shellcheck disable=SC2164
    cd - # Volta para o diretório anterior
  done
}

# Inicia os servidores principais
start_servers "${directories[@]}"

# Inicia os hubs
start_servers "${hubs[@]}"

# Inicia os servidores de Bedwars
start_servers "${bedwars_servers[@]}"