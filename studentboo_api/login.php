<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['email']) && isset($_POST['password'])) {

        $email    = $_POST['email'];
        $password = $_POST['password'];

        try {
            $sql  = "SELECT id, nama FROM users WHERE email = ? AND password = ?";
            $stmt = $c->prepare($sql);
            $stmt->bind_param("ss", $email, $password);
            $stmt->execute();
            $result = $stmt->get_result();

            if ($result->num_rows > 0) {
                $row = $result->fetch_assoc();
                echo json_encode(array(
                    "result"  => "SUCCESS",
                    "user_id" => (int) $row['id'],  
                    "nama"    => $row['nama']
                ));
            } else {
                echo json_encode(array("result" => "ERROR", "message" => "Email atau password salah"));
            }

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Login gagal, coba lagi"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "email dan password wajib dikirim"));
    }
?>