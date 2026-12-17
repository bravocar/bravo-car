package br.com.bravo.car;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.widget.Toast;

/** Resposta do Android à instalação da versão nova (registrado só no canal "direto"). */
public class Instalacao extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        int status = i.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            // o Android quer que o usuário confirme: mostra a tela "Deseja atualizar este app?"
            @SuppressWarnings("deprecation")
            Intent confirmar = i.getParcelableExtra(Intent.EXTRA_INTENT);
            if (confirmar != null) c.startActivity(confirmar.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else if (status != PackageInstaller.STATUS_SUCCESS) {
            String motivo = status == PackageInstaller.STATUS_FAILURE_ABORTED ? "cancelada"
                    : status == PackageInstaller.STATUS_FAILURE_CONFLICT ? "a assinatura não é a mesma do app instalado"
                    : status == PackageInstaller.STATUS_FAILURE_STORAGE ? "falta espaço no celular"
                    : "erro " + status;
            Toast.makeText(c, "Atualização não instalada: " + motivo, Toast.LENGTH_LONG).show();
        }
    }
}
