// swift-tools-version: 5.9
import PackageDescription

// The app's own native code, as a Capacitor plugin so `npx cap sync ios` adds it to the app like any other plugin.
let package = Package(
    name: "PipsqueakNative",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "PipsqueakNative",
            targets: ["PipsqueakNativePlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0"),
        .package(url: "https://github.com/TelemetryDeck/SwiftSDK.git", from: "2.2.0"),
        .package(url: "https://github.com/googleads/swift-package-manager-google-mobile-ads.git", from: "13.0.0"),
        .package(url: "https://github.com/googleads/swift-package-manager-google-user-messaging-platform.git", from: "3.0.0")
    ],
    targets: [
        .target(
            name: "PipsqueakNativePlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm"),
                .product(name: "TelemetryDeck", package: "SwiftSDK"),
                .product(name: "GoogleMobileAds", package: "swift-package-manager-google-mobile-ads"),
                .product(name: "GoogleUserMessagingPlatform", package: "swift-package-manager-google-user-messaging-platform")
            ],
            path: "ios/Sources/PipsqueakNativePlugin")
    ]
)
