<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['course_id']) && isset($_POST['group_id']) && isset($_POST['nama'])
        && isset($_POST['tipe']) && isset($_POST['bobot']) && isset($_POST['jumlah_item'])) {

        $course_id   = (int) $_POST['course_id'];
        $group_id    = (int) $_POST['group_id'];
        $nama        = $_POST['nama'];
        $tipe        = $_POST['tipe'];
        $bobot       = (int) $_POST['bobot'];
        $jumlah_item = (int) $_POST['jumlah_item'];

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
        if ($jumlah_item < 1 || $jumlah_item > 20) {
            echo json_encode(array("result" => "ERROR", "message" => "Jumlah item harus 1 sampai 20"));
            die();
        }

        $component_id = 0;   

        try {
            $stmt0 = $c->prepare("SELECT id FROM grade_groups WHERE id = ? AND course_id = ?");
            $stmt0->bind_param("ii", $group_id, $course_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Kelompok tidak ditemukan"));
                die();
            }

            $stmt = $c->prepare("INSERT INTO components(course_id, group_id, nama, tipe, bobot, jumlah_item)
                                 VALUES(?, ?, ?, ?, ?, ?)");
            $stmt->bind_param("iissii", $course_id, $group_id, $nama, $tipe, $bobot, $jumlah_item);
            $stmt->execute();

            $stmt2 = $c->prepare("SELECT LAST_INSERT_ID() AS id");
            $stmt2->execute();
            $result2      = $stmt2->get_result();
            $row          = $result2->fetch_assoc();
            $component_id = (int) $row['id'];

           
            $stmt3 = $c->prepare("INSERT INTO items(course_id, component_id, judul, urutan)
                                  VALUES(?, ?, ?, ?)");
            $judul  = "";
            $urutan = 0;
            $stmt3->bind_param("iisi", $course_id, $component_id, $judul, $urutan);
            for ($i = 1; $i <= $jumlah_item; $i++) {
                if ($jumlah_item == 1) {
                    $judul = $nama;
                } else {
                    $judul = $nama . " " . $i;
                }
                $urutan = $i;
                $stmt3->execute();   
            }

            echo json_encode(array("result" => "SUCCESS", "component_id" => $component_id));

        } catch (Exception $e) {
            if ($component_id > 0) {
                try {
                    $stmt9 = $c->prepare("DELETE FROM components WHERE id = ?");
                    $stmt9->bind_param("i", $component_id);
                    $stmt9->execute();
                } catch (Exception $e2) {
                }
            }
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menambah komponen"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter komponen belum lengkap"));
    }
?>