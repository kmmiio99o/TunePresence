cmake_minimum_required(VERSION 3.22.1)
project(tunepresence)

find_package(discord_partner_sdk REQUIRED CONFIG)

add_library(tunepresence SHARED discord_bridge.cpp)
target_compile_features(tunepresence PRIVATE cxx_std_20)
target_link_libraries(
    tunepresence
    PRIVATE
    discord_partner_sdk::discord_partner_sdk
    android
    log
)
