package com.cideco.monitoring.encryption.services.impl;

import java.security.GeneralSecurityException;
import java.security.Security;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.cideco.monitoring.encryption.exceptions.CryptoException;
import com.cideco.monitoring.encryption.model.MessageFrame;
import com.cideco.monitoring.encryption.services.CryptoService;

@Service
public class CryptoServiceImpl implements CryptoService {

	private static final Logger log = LoggerFactory.getLogger(CryptoServiceImpl.class);

	private static final byte[] PREFIX_AAD = "CIDECO".getBytes();

	private static final byte[] KSIG_AAD = "Cideco Deriv Clef Signature".getBytes();

	private static final byte[] KAES_AAD = "Cideco Deriv Clef Chiffrement".getBytes();

	private static final String MAC_ALGORITHM = "HmacSHA256";

	private static final int NONCEAES_SIZE = 12;
	private static final int KAES_SIZE = 16;

	public CryptoServiceImpl() {
		Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
	}

	public byte[] getKsig(byte[] key, byte[] nonce) throws GeneralSecurityException {
		byte[] data = new byte[nonce.length + KSIG_AAD.length];
		System.arraycopy(KSIG_AAD, 0, data, 0, KSIG_AAD.length);
		System.arraycopy(nonce, 0, data, KSIG_AAD.length, nonce.length);
		return getMac(key, data);
	}

	public byte[] getKaes(byte[] key, byte[] nonce) throws GeneralSecurityException {
		byte[] data = new byte[nonce.length + KAES_AAD.length];
		System.arraycopy(KAES_AAD, 0, data, 0, KAES_AAD.length);
		System.arraycopy(nonce, 0, data, KAES_AAD.length, nonce.length);
		return getMac(key, data);
	}

	public MessageFrame encryptContent(MessageFrame frame, String keyHex) throws CryptoException {
		try {
			byte dataBytes[] = frame.getData();
			byte[] keyBytes = Hex.decodeHex(keyHex);
			byte[] ksig = this.getKsig(keyBytes, frame.getNonce());
			byte[] aes = this.getKaes(keyBytes, frame.getNonce());
			byte[] kaes = Arrays.copyOfRange(aes, 0, KAES_SIZE);
			byte[] nonceAes = Arrays.copyOfRange(aes, KAES_SIZE, KAES_SIZE + NONCEAES_SIZE);

			SecretKeySpec key = new SecretKeySpec(kaes, "AES");
			Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding", BouncyCastleProvider.PROVIDER_NAME);
			cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(nonceAes));
			byte[] outputText = cipher.doFinal(dataBytes);
			byte[] tocheck = Arrays.concatenate(frame.getNonce(), outputText);
			frame.setSignature(Arrays.copyOf(this.getMac(ksig, tocheck), 4));
			frame.setData(outputText);
			log.debug("Encrypted DATA : " + Hex.encodeHexString(outputText));
			log.debug("Signature : " + Hex.encodeHexString(frame.getSignature()));
			return frame;
		} catch (Exception e) {
			throw new CryptoException(e);
		}
	}

	@Override
	public MessageFrame decryptContent(MessageFrame frame, String keyHex) throws CryptoException {
		try {
			byte dataBytes[] = frame.getData();
			byte[] keyBytes = Hex.decodeHex(keyHex);
			byte[] ksig = this.getKsig(keyBytes, frame.getNonce());
			byte[] aes = this.getKaes(keyBytes, frame.getNonce());
			byte[] kaes = Arrays.copyOfRange(aes, 0, KAES_SIZE);
			byte[] nonceAes = Arrays.copyOfRange(aes, KAES_SIZE, KAES_SIZE + NONCEAES_SIZE);
			SecretKeySpec key = new SecretKeySpec(kaes, "AES");
			Cipher cipher = Cipher.getInstance("AES/CTR/NoPadding", BouncyCastleProvider.PROVIDER_NAME);
			cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(nonceAes));
			byte[] outputText = cipher.doFinal(dataBytes);
			frame.setData(outputText);
			byte[] tocheck = Arrays.concatenate(frame.getNonce(), dataBytes);
			byte[] calculatedSignature = Arrays.copyOf(this.getMac(ksig, tocheck), 4);
			log.debug("Decrypted DATA : " + Hex.encodeHexString(outputText));
			log.debug("Signature : " + Hex.encodeHexString(calculatedSignature));
			if (!Arrays.areEqual(calculatedSignature, frame.getSignature())) {
				throw new CryptoException("Corrupted message --> Calculated signature (" + calculatedSignature
						+ ") does not correspond to input message signature (" + frame.getSignature() + ")");
			}
			return frame;
		} catch (Exception e) {
			if (e instanceof CryptoException) {
				throw (CryptoException) e;
			}
			throw new CryptoException(e);
		}
	}

	protected byte[] getAdditionalData(byte[] data) {
		byte additionalData[] = new byte[PREFIX_AAD.length + 1];
		System.arraycopy(PREFIX_AAD, 0, additionalData, 0, PREFIX_AAD.length);
		additionalData[PREFIX_AAD.length] = (byte) data.length;
		return additionalData;
	}

	protected byte[] getMac(byte[] key, byte[] data) throws GeneralSecurityException {
		SecretKeySpec secretKeySpec = new SecretKeySpec(key, MAC_ALGORITHM);
		Mac mac = Mac.getInstance(MAC_ALGORITHM);
		mac.init(secretKeySpec);
		return mac.doFinal(data);
	}

}
