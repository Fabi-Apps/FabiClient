use base64::Engine as _;
use minisign_verify::{PublicKey, Signature};

#[test]
fn signature_matches_embedded_key() {
    let pubkey = "dW50cnVzdGVkIGNvbW1lbnQ6IG1pbmlzaWduIHB1YmxpYyBrZXkgMURFNUIwRjJDMDk3QzQ4MgpSV1NDeEpmQThyRGxIUzRxWFVrQzBKVGxDQ1F1Q0R0dzlkS3hCcmJNNnVKdllDOWhKT0pVVklrYQo=";
    let sig_bytes = std::fs::read("target/release/FabiClientSetup.exe.minisig").unwrap();
    let signature = base64::engine::general_purpose::STANDARD.encode(sig_bytes);
    let decode = |s: &str| String::from_utf8(base64::engine::general_purpose::STANDARD.decode(s).unwrap()).unwrap();
    let key = PublicKey::decode(decode(pubkey).trim()).unwrap();
    let sig = Signature::decode(decode(&signature).trim()).unwrap();
    let bytes = std::fs::read("target/release/FabiClientSetup.exe").unwrap();
    key.verify(&bytes, &sig, true).expect("la firma debe verificar con la PUBKEY embebida");
}
