use base64::Engine as _;
use minisign_verify::{PublicKey, Signature};

#[test]
fn signature_matches_embedded_key() {
    let pubkey = "dW50cnVzdGVkIGNvbW1lbnQ6IG1pbmlzaWduIHB1YmxpYyBrZXk6IDNFNkY5RkY4QUREOUE4NzQKUldSMHFObXQrSjl2UHV4QlVxWldscTA5cGQ3b2JXcHZwdklRYjVVRWV4Rm9hVDl1Z2pUZDNoWkwK";
    let sig_bytes = std::fs::read("target/release/FabiClientSetup.exe.minisig").unwrap();
    let signature = base64::engine::general_purpose::STANDARD.encode(sig_bytes);
    let decode = |s: &str| String::from_utf8(base64::engine::general_purpose::STANDARD.decode(s).unwrap()).unwrap();
    let key = PublicKey::decode(decode(pubkey).trim()).unwrap();
    let sig = Signature::decode(decode(&signature).trim()).unwrap();
    let bytes = std::fs::read("target/release/FabiClientSetup.exe").unwrap();
    key.verify(&bytes, &sig, true).expect("la firma debe verificar con la PUBKEY embebida");
}
