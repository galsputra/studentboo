<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['component_id']) && isset($_POST['nama'])
        && isset($_POST['tipe']) && isset($_POST['bobot'])) {

        $component_id = (int) $_POST['component_id'];
        $nama         = $_POST['nama'];
        $tipe         = $_POST['tipe'];
        $bobot        = (int) $_POST['bobot'];

        if ($nama == "") {
            echo json_encode(array("result" => "ERROR", "message" => "Nama komponen wajib diisi"));
            die();
        }
        if ($tipe != "tugas" && $tipe != "quiz" && $tipe != "ujian"
            && $tipe != "project" && $tipe != "lainnya") {
            echo json_encode(array("result" => "ERROR", "message" => "Tipe harus tugas, quiz, ujian, project, atau lainnya"));
            die();
        }
        if ($bobot < 1 || $bobot > 100) {
            echo json_encode(array("result" => "ERROR", "message" => "Bobot harus 1 sampai 100"));
            die();
        }

        try {
            $stmt0 = $c->prepare("SELECT id FROM components WHERE id = ?");
            $stmt0->bind_param("i", $component_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Komponen tidak ditemukan"));
                die();
            }

            $stmt = $c->prepare("UPDATE components SET nama = ?, tipe = ?, bobot = ? WHERE id = ?");
            $stmt->bind_param("ssii", $nama, $tipe, $bobot, $component_id);
            $stmt->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal mengubah komponen"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter komponen belum lengkap"));
    }
?>